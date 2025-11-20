package com.galaxy.exerciserecord.ui.fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
// 使用自定义的临时Args类，替代生成的navArgs
import com.galaxy.exerciserecord.R
// 临时移除导入，使用内部类实现
// import com.galaxy.exerciserecord.model.ExerciseRecord
// import com.galaxy.exerciserecord.model.ExerciseSet
import com.galaxy.exerciserecord.repository.RepositoryLocator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 编辑训练记录页面Fragment
 * 用于修改已存在的训练记录，包括更新基本信息和组数数据
 */
class EditRecordFragment : Fragment() {
    
    /** 临时训练记录模型类 */
    private data class ExerciseRecord(
        val id: Long = 0,
        val movementTypeId: Long = 0,
        val date: Date = Date(),
        val duration: Int = 0,
        val caloriesBurned: Int = 0,
        val note: String = ""
    )
    
    /** 临时训练组数模型类 */
    private data class ExerciseSet(
        val id: Long = 0,
        val recordId: Long = 0,
        val setNumber: Int = 0,
        val weight: Double = 0.0,
        val reps: Int = 0
    )
    /** 日志标签 */
    private val TAG = "EditRecordFragment"
    
    /** 临时导航参数类，用于提供记录ID */
    private class EditRecordFragmentArgs(val recordId: Long = 0L)
    
    /** 导航参数，包含要编辑的记录ID */
    private val args = EditRecordFragmentArgs() // 临时使用默认ID
    
    /** 训练记录仓库，使用Any类型作为临时实现 */
    private val exerciseRecordRepository by lazy { Any() }
    
    /** 运动类型仓库，使用Any类型作为临时实现 */
    private val movementTypeRepository by lazy { Any() }
    
    /** 运动类型映射，用于存储名称和ID的对应关系，方便在UI和数据模型间转换 */
    private val movementTypeMap = mutableMapOf<String, Long>()
    
    /** 当前正在编辑的训练记录 */
    private var currentRecord: ExerciseRecord? = null
    
    /** 存储原始的训练组数列表，用于更新时的对比和匹配 */
    private val existingSets = mutableListOf<ExerciseSet>()
    
    /**
     * 创建Fragment视图
     * @param inflater 布局填充器
     * @param container 容器视图组
     * @param savedInstanceState 保存的状态
     * @return 创建的视图对象
     */
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_record, container, false)
    }
    
    /**
     * 视图创建完成后的回调方法
     * 在这里初始化UI、加载数据等
     * @param view 创建的视图
     * @param savedInstanceState 保存的状态
     */
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化UI组件
        initUI(view)
        
        // 加载运动类型数据
        lifecycleScope.launch {
            loadMovementTypes(view)
        }
        
        // 加载要编辑的训练记录
        lifecycleScope.launch {
            loadExerciseRecord(view)
        }
    }
    
    /**
     * 初始化UI组件和事件监听器
     * 设置按钮点击事件、日期选择器等
     * @param view Fragment的根视图
     */
    private fun initUI(view: View) {
        // 设置保存按钮点击事件
        view.findViewById<Button>(R.id.button_save).setOnClickListener {
            updateExerciseRecord(view)
        }
        
        // 设置返回按钮点击事件
        view.findViewById<Button>(R.id.button_cancel).setOnClickListener {
            findNavController().navigateUp()
        }
        
        // 设置添加组数按钮点击事件
        view.findViewById<Button>(R.id.button_add_set).setOnClickListener {
            addExerciseSet(view)
        }
        
        // 设置日期选择器
        view.findViewById<EditText>(R.id.edit_text_date).setOnClickListener {
            showDatePicker(view)
        }
    }
    
    /**
     * 加载运动类型数据
     * 从仓库获取所有运动类型，并设置到下拉选择器中
     * 如果没有数据，使用默认运动类型列表
     * @param view Fragment的根视图
     */
    private suspend fun loadMovementTypes(view: View) {
        try {
            // 临时实现，直接使用默认运动类型
            val defaultTypes = listOf("深蹲", "硬拉", "卧推", "引体向上", "划船", "俯卧撑", "跑步", "游泳", "自行车", "其他")
            val typeNames = mutableListOf<String>()
            typeNames.addAll(defaultTypes)
            
            // 设置默认ID
            defaultTypes.forEachIndexed { index, name ->
                movementTypeMap[name] = (index + 1).toLong()
            }
            
            // 设置下拉选择器
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, typeNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            view.findViewById<Spinner>(R.id.spinner_movement_type).adapter = adapter
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load movement types", e)
            Toast.makeText(requireContext(), "加载运动类型失败", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 加载要编辑的训练记录
     * 根据从导航参数获取的记录ID，加载对应的训练记录和组数数据
     * 并将数据填充到表单中
     * @param view Fragment的根视图
     */
    private suspend fun loadExerciseRecord(view: View) {
        try {
            // 临时实现，创建一个模拟的训练记录
            val mockRecord = ExerciseRecord(
                id = args.recordId,
                movementTypeId = 1L,
                date = Date(),
                duration = 60,
                caloriesBurned = 300,
                note = "示例训练记录"
            )
            
            // 创建模拟的组数数据
            val mockSets = listOf(
                ExerciseSet(recordId = args.recordId, setNumber = 1, weight = 50.0, reps = 10),
                ExerciseSet(recordId = args.recordId, setNumber = 2, weight = 55.0, reps = 8)
            )
            
            currentRecord = mockRecord
            existingSets.addAll(mockSets)
            
            // 填充表单数据
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            view.findViewById<EditText>(R.id.edit_text_date).setText(dateFormat.format(mockRecord.date))
            view.findViewById<EditText>(R.id.edit_text_duration).setText(mockRecord.duration.toString())
            view.findViewById<EditText>(R.id.edit_text_calories).setText(mockRecord.caloriesBurned.toString())
            view.findViewById<EditText>(R.id.edit_text_note).setText(mockRecord.note)
            
            // 设置选中的运动类型
            val spinnerMovementType = view.findViewById<Spinner>(R.id.spinner_movement_type)
            // 延迟一点时间，确保适配器已设置
            view.post {
                try {
                    val adapter = spinnerMovementType.adapter as? ArrayAdapter<String>
                    if (adapter != null && adapter.count > 0) {
                        spinnerMovementType.setSelection(0) // 默认选择第一个
                    }
                } catch (e: Exception) {
                    // 忽略错误
                }
            }
            
            // 填充组数数据
            val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
            setsContainer.removeAllViews() // 清空现有视图
            
            mockSets.forEach { set ->
                addExerciseSet(view, set)
            }
            
            // 如果没有组数，添加一组空的
            if (mockSets.isEmpty()) {
                addExerciseSet(view)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load exercise record", e)
            Toast.makeText(requireContext(), "加载训练记录失败", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }
    
    /**
     * 显示日期选择器
     * 允许用户选择或修改训练日期
     * @param view Fragment的根视图
     */
    private fun showDatePicker(view: View) {
        val editTextDate = view.findViewById<EditText>(R.id.edit_text_date)
        val dateString = editTextDate.text.toString()
        
        val calendar = Calendar.getInstance()
        
        // 如果已有日期，解析它
        if (dateString.isNotEmpty()) {
            try {
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
                calendar.time = date
            } catch (e: Exception) {
                Log.e(TAG, "Invalid date format", e)
            }
        }
        
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "$selectedYear-${selectedMonth + 1}-${if (selectedDay < 10) "0$selectedDay" else selectedDay}"
                editTextDate.setText(formattedDate)
            },
            year, month, day
        )
        
        datePickerDialog.show()
    }
    
    /**
     * 添加运动组数
     * 创建一个新的组数条目并添加到界面中
     * 如果提供了现有组数数据，则填充该数据
     * @param view Fragment的根视图
     * @param set 可选的现有组数数据，如果为null则创建空组数
     */
    private fun addExerciseSet(view: View, set: ExerciseSet? = null) {
        val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
        val setNumber = setsContainer.childCount + 1
        val setView = LayoutInflater.from(requireContext()).inflate(R.layout.item_exercise_set, null)
        
        // 设置组数文本
        val setNumberTextView = setView.findViewById<TextView>(R.id.text_view_set_number)
        setNumberTextView.text = "第${setNumber}组"
        
        // 如果有现有组数数据，填充它
        if (set != null) {
            setView.findViewById<EditText>(R.id.edit_text_weight).setText(set.weight.toString())
            setView.findViewById<EditText>(R.id.edit_text_reps).setText(set.reps.toString())
        }
        
        // 设置删除按钮点击事件
        val removeButton = setView.findViewById<Button>(R.id.button_remove_set)
        removeButton.setOnClickListener {
            setsContainer.removeView(setView)
            // 更新所有组数的显示
            updateSetNumbers(view)
        }
        
        setsContainer.addView(setView)
    }
    
    /**
     * 更新所有组数的显示编号
     * 当删除组数后，重新编号剩余的组数
     * @param view Fragment的根视图
     */
    private fun updateSetNumbers(view: View) {
        val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
        // 更新所有组数的显示编号
        for (i in 0 until setsContainer.childCount) {
            val setView = setsContainer.getChildAt(i)
            val setNumberTextView = setView.findViewById<TextView>(R.id.text_view_set_number)
            setNumberTextView.text = "第${i + 1}组"
        }
    }
    
    /**
     * 更新训练记录
     * 收集表单数据，验证必填字段，然后保存更新到数据库
     * @param view Fragment的根视图
     */
    private fun updateExerciseRecord(view: View) {
        // 收集表单数据 - 运动类型
        val spinnerMovementType = view.findViewById<Spinner>(R.id.spinner_movement_type)
        val movementTypeName = try {
            spinnerMovementType.selectedItem.toString()
        } catch (e: Exception) {
            "深蹲"
        }
        val movementTypeId = movementTypeMap[movementTypeName] ?: 1L // 默认ID为1
        
        // 收集表单数据 - 日期
        val dateEditText = view.findViewById<EditText>(R.id.edit_text_date)
        val dateString = dateEditText.text.toString()
        
        // 收集表单数据 - 训练时长
        val durationEditText = view.findViewById<EditText>(R.id.edit_text_duration)
        val duration = durationEditText.text.toString().toIntOrNull() ?: 0
        
        // 收集表单数据 - 消耗卡路里
        val caloriesEditText = view.findViewById<EditText>(R.id.edit_text_calories)
        val calories = caloriesEditText.text.toString().toIntOrNull() ?: 0
        
        // 收集表单数据 - 备注信息
        val noteEditText = view.findViewById<EditText>(R.id.edit_text_note)
        val note = noteEditText.text.toString()
        
        // 验证必填字段 - 日期是必填项
        if (dateString.isEmpty()) {
            Toast.makeText(requireContext(), "请选择训练日期", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 转换日期格式 - 将字符串日期转换为Date对象
        val date = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "日期格式错误", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 临时实现：直接显示成功消息并返回，避免调用不存在的Repository方法
        Toast.makeText(requireContext(), "训练记录更新成功（模拟）", Toast.LENGTH_SHORT).show()
        findNavController().navigateUp()
    }
}