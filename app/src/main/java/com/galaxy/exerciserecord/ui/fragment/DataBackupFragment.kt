package com.galaxy.exerciserecord.ui.fragment

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.DocumentsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.galaxy.exerciserecord.R
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import com.galaxy.exerciserecord.repository.DataBackupManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DataBackupFragment : Fragment() {
    
    private lateinit var rootView: View
    private lateinit var buttonExportData: Button
    private lateinit var buttonImportData: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var textViewStatus: TextView
    private lateinit var dataBackupManager: DataBackupManager
    
    private companion object {
        const val PERMISSION_REQUEST_CODE = 1001
    }
    
    // 选择文件的ActivityResultContract
    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == android.app.Activity.RESULT_OK) {
            val uri = it.data?.data
            uri?.let { fileUri ->
                handleSelectedFile(fileUri);
            }
        }
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_data_backup, container, false)
        return rootView
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化视图引用
        buttonExportData = rootView.findViewById(R.id.buttonExportData)
        buttonImportData = rootView.findViewById(R.id.buttonImportData)
        progressBar = rootView.findViewById(R.id.progressBar)
        textViewStatus = rootView.findViewById(R.id.textViewStatus)
        
        dataBackupManager = DataBackupManager(requireContext())
        
        setupListeners()
    }
    
    private fun setupListeners() {
        // 导出数据按钮点击事件
        buttonExportData.setOnClickListener {
            // 检查存储权限
            if (checkStoragePermission()) {
                exportData()
            } else {
                requestStoragePermission()
            }
        }
        
        // 导入数据按钮点击事件
        buttonImportData.setOnClickListener {
            // 检查存储权限
            if (checkStoragePermission()) {
                importData()
            } else {
                requestStoragePermission()
            }
        }
    }
    
    /**
     * 检查存储权限
     */
    private fun checkStoragePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * 请求存储权限
     */
    private fun requestStoragePermission() {
        requestPermissions(
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            PERMISSION_REQUEST_CODE
        )
    }
    
    /**
     * 处理权限请求结果
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "权限已授予", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "需要存储权限来进行数据备份和恢复", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 导出数据
     */
    private fun exportData() {
        // 显示加载状态
        progressBar.visibility = View.VISIBLE
        textViewStatus.text = "正在导出数据..."
        
        CoroutineScope(Dispatchers.IO).launch {
            val filePath = dataBackupManager.exportAllData()
            
            withContext(Dispatchers.Main) {
                // 隐藏加载状态
                progressBar.visibility = View.GONE
                
                if (filePath != null) {
                    textViewStatus.text = "导出成功: $filePath"
                    Toast.makeText(requireContext(), "数据导出成功", Toast.LENGTH_SHORT).show()
                    
                    // 显示成功对话框
                    AlertDialog.Builder(requireContext())
                        .setTitle("导出成功")
                        .setMessage("数据已成功导出到:\n$filePath")
                        .setPositiveButton("打开文件夹") { _, _ ->
                            openBackupFolder()
                        }
                        .setNegativeButton("确定", null)
                        .show()
                } else {
                    textViewStatus.text = "导出失败"
                    Toast.makeText(requireContext(), "数据导出失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * 导入数据
     */
    private fun importData() {
        // 弹出选择文件对话框
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/json"
            
            // 设置默认目录为备份文件夹
            val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).resolve("backups")
            putExtra(DocumentsContract.EXTRA_INITIAL_URI, backupDir)
        }
        
        selectFileLauncher.launch(intent)
    }
    
    /**
     * 处理选择的文件
     */
    private fun handleSelectedFile(uri: Uri) {
        // 确认是否覆盖现有数据
        AlertDialog.Builder(requireContext())
            .setTitle("确认导入")
            .setMessage("导入数据将覆盖现有数据，是否继续？")
            .setPositiveButton("覆盖导入") { _, _ ->
                startImport(uri, true)
            }
            .setNeutralButton("合并导入") { _, _ ->
                startImport(uri, false)
            }
            .setNegativeButton("取消", null)
            .show()
    }
    
    /**
     * 开始导入数据
     */
    private fun startImport(uri: Uri, overwrite: Boolean) {
        // 显示加载状态
        progressBar.visibility = View.VISIBLE
        textViewStatus.text = "正在导入数据..."
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 复制文件到临时位置
                val tempFile = requireContext().cacheDir.resolve("temp_backup.json")
                requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
                    tempFile.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                
                // 导入数据
                val success = dataBackupManager.importData(tempFile.absolutePath, overwrite)
                
                withContext(Dispatchers.Main) {
                    // 隐藏加载状态
                progressBar.visibility = View.GONE
                
                if (success) {
                    textViewStatus.text = "导入成功"
                        Toast.makeText(requireContext(), "数据导入成功", Toast.LENGTH_SHORT).show()
                        
                        // 显示重启提示
                        AlertDialog.Builder(requireContext())
                            .setTitle("导入成功")
                            .setMessage("数据已成功导入。请重启应用以应用更改。")
                            .setPositiveButton("确定", null)
                            .show()
                    } else {
                    textViewStatus.text = "导入失败"
                        Toast.makeText(requireContext(), "数据导入失败，请检查文件格式是否正确", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                      progressBar.visibility = View.GONE
                      textViewStatus.text = "导入失败: ${e.message}"
                    Toast.makeText(requireContext(), "导入过程中发生错误", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    /**
     * 打开备份文件夹
     */
    private fun openBackupFolder() {
        val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS).resolve("backups")
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.fromFile(backupDir), "resource/folder")
        }
        
        if (intent.resolveActivity(requireContext().packageManager) != null) {
            startActivity(intent)
        } else {
            // 如果没有文件管理器，尝试使用ACTION_GET_CONTENT
            val alternativeIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, backupDir)
            }
            startActivity(alternativeIntent)
        }
    }
}