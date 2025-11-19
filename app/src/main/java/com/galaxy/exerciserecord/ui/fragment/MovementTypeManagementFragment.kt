package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.model.MovementType
import com.galaxy.exerciserecord.repository.RepositoryLocator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 运动类型管理Fragment
 * 实现运动类型的增删改查和分类管理功能
 */
class MovementTypeManagementFragment : Fragment() {
    private val TAG = "MovementTypeManagementFragment"
    private lateinit var binding: View
    private val movementTypeRepository by lazy {
        RepositoryLocator.instance.movementTypeRepository
    }
    private val movementTypes = mutableListOf<MovementType>()
    private val adapter by lazy {
        MovementTypeAdapter()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = inflater.inflate(R.layout.fragment_movement_type_management, container, false)
        return binding
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 设置RecyclerView
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView_movement_types)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        recyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )

        // 加载运动类型数据
        loadMovementTypes()

        // 设置添加按钮点击事件
        view.findViewById<Button>(R.id.btn_add_movement_type).setOnClickListener {
            showAddMovementTypeDialog()
        }

        // 设置添加分类按钮点击事件
        view.findViewById<Button>(R.id.btn_add_category).setOnClickListener {
            showAddCategoryDialog()
        }
    }

    /**
     * 加载所有运动类型数据
     */
    private fun loadMovementTypes() {
        lifecycleScope.launch {
            try {
                val types = movementTypeRepository.getAllMovementTypes()
                withContext(Dispatchers.Main) {
                    movementTypes.clear()
                    movementTypes.addAll(types)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load movement types", e)
                Toast.makeText(requireContext(), "加载运动类型失败", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * 显示添加运动类型对话框
     */
    private fun showAddMovementTypeDialog() {
        lifecycleScope.launch {
            try {
                val categories = movementTypeRepository.getAllCategories()
                withContext(Dispatchers.Main) {
                    val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_movement_type, null)
                    val etName = dialogView.findViewById<EditText>(R.id.et_movement_type_name)
                    val etCategory = dialogView.findViewById<EditText>(R.id.et_movement_type_category)
                    val etDescription = dialogView.findViewById<EditText>(R.id.et_movement_type_description)

                    AlertDialog.Builder(requireContext())
                        .setTitle("添加运动类型")
                        .setView(dialogView)
                        .setPositiveButton("确定") { _, _ ->
                            val name = etName.text.toString().trim()
                            val category = etCategory.text.toString().trim()
                            val description = etDescription.text.toString().trim()

                            if (name.isEmpty() || category.isEmpty()) {
                                Toast.makeText(requireContext(), "名称和分类不能为空", Toast.LENGTH_SHORT).show()
                                return@setPositiveButton
                            }

                            // 添加运动类型
                            addMovementType(name, category, description)
                        }
                        .setNegativeButton("取消", null)
                        .show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to show add dialog", e)
            }
        }
    }

    /**
     * 显示添加分类对话框
     */
    private fun showAddCategoryDialog() {
        val etCategory = EditText(requireContext())
        etCategory.hint = "输入分类名称"
        etCategory.setPadding(30, 30, 30, 30)

        AlertDialog.Builder(requireContext())
            .setTitle("添加分类")
            .setView(etCategory)
            .setPositiveButton("确定") { _, _ ->
                val category = etCategory.text.toString().trim()
                if (category.isEmpty()) {
                    Toast.makeText(requireContext(), "分类名称不能为空", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // 创建一个临时运动类型来添加分类
                addMovementType("新增运动", category, "")
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 添加运动类型
     */
    private fun addMovementType(name: String, category: String, description: String?) {
        lifecycleScope.launch {
            try {
                val newType = MovementType(
                    name = name,
                    category = category,
                    description = if (description.isNullOrEmpty()) null else description,
                    isSystem = false
                )
                movementTypeRepository.insertMovementType(newType)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "添加成功", Toast.LENGTH_SHORT).show()
                    loadMovementTypes() // 重新加载数据
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to add movement type", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "添加失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 编辑运动类型
     */
    private fun editMovementType(movementType: MovementType) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_movement_type, null)
        val etName = dialogView.findViewById<EditText>(R.id.et_movement_type_name)
        val etCategory = dialogView.findViewById<EditText>(R.id.et_movement_type_category)
        val etDescription = dialogView.findViewById<EditText>(R.id.et_movement_type_description)

        // 填充现有数据
        etName.setText(movementType.name)
        etCategory.setText(movementType.category)
        etDescription.setText(movementType.description ?: "")

        AlertDialog.Builder(requireContext())
            .setTitle("编辑运动类型")
            .setView(dialogView)
            .setPositiveButton("确定") { _, _ ->
                val name = etName.text.toString().trim()
                val category = etCategory.text.toString().trim()
                val description = etDescription.text.toString().trim()

                if (name.isEmpty() || category.isEmpty()) {
                    Toast.makeText(requireContext(), "名称和分类不能为空", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // 更新运动类型
                val updatedType = movementType.copy(
                    name = name,
                    category = category,
                    description = if (description.isEmpty()) null else description
                )
                updateMovementType(updatedType)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 更新运动类型
     */
    private fun updateMovementType(movementType: MovementType) {
        lifecycleScope.launch {
            try {
                val result = movementTypeRepository.updateMovementType(movementType)
                withContext(Dispatchers.Main) {
                    if (result > 0) {
                        Toast.makeText(requireContext(), "更新成功", Toast.LENGTH_SHORT).show()
                        loadMovementTypes() // 重新加载数据
                    } else {
                        Toast.makeText(requireContext(), "系统预设类型不允许修改", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update movement type", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "更新失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 删除运动类型
     */
    private fun deleteMovementType(movementType: MovementType) {
        if (movementType.isSystem) {
            Toast.makeText(requireContext(), "系统预设类型不允许删除", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("删除确认")
            .setMessage("确定要删除运动类型 '${movementType.name}' 吗？")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val result = movementTypeRepository.deleteMovementType(movementType.id)
                        withContext(Dispatchers.Main) {
                            if (result > 0) {
                                Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show()
                                loadMovementTypes() // 重新加载数据
                            } else {
                                Toast.makeText(requireContext(), "删除失败", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to delete movement type", e)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "删除失败", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    /**
     * 运动类型适配器
     */
    inner class MovementTypeAdapter : RecyclerView.Adapter<MovementTypeAdapter.ViewHolder>() {
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvCategory: TextView = itemView.findViewById(R.id.tv_category)
            val tvName: TextView = itemView.findViewById(R.id.tv_movement_type_name)
            val tvDescription: TextView = itemView.findViewById(R.id.tv_movement_type_description)
            val ibEdit: ImageButton = itemView.findViewById(R.id.ib_edit)
            val ibDelete: ImageButton = itemView.findViewById(R.id.ib_delete)
            val tvSystemMark: TextView = itemView.findViewById(R.id.tv_system_mark)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_movement_type, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val movementType = movementTypes[position]
            
            holder.tvCategory.text = movementType.category
            holder.tvName.text = movementType.name
            holder.tvDescription.text = movementType.description ?: "无描述"
            
            // 显示系统标记
            if (movementType.isSystem) {
                holder.tvSystemMark.visibility = View.VISIBLE
                holder.ibEdit.isEnabled = false
                holder.ibDelete.isEnabled = false
            } else {
                holder.tvSystemMark.visibility = View.GONE
                holder.ibEdit.isEnabled = true
                holder.ibDelete.isEnabled = true
            }

            // 设置编辑按钮点击事件
            holder.ibEdit.setOnClickListener {
                editMovementType(movementType)
            }

            // 设置删除按钮点击事件
            holder.ibDelete.setOnClickListener {
                deleteMovementType(movementType)
            }
        }

        override fun getItemCount(): Int = movementTypes.size
    }
}