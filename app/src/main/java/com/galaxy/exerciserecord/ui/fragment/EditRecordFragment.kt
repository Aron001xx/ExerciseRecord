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
import androidx.navigation.fragment.navArgs
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.ExerciseSet
import com.galaxy.exerciserecord.repository.RepositoryLocator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class EditRecordFragment : Fragment() {
    private val TAG = "EditRecordFragment"
    private val args: EditRecordFragmentArgs by navArgs()
    
    private val exerciseRecordRepository by lazy {
        RepositoryLocator.instance.exerciseRecordRepository
    }
    
    private val movementTypeRepository by lazy {
        RepositoryLocator.instance.movementTypeRepository
    }
    
    // 运动类型映射，用于存储名称和ID的对应关系
    private val movementTypeMap = mutableMapOf<String, Long>()
    private var currentRecord: ExerciseRecord? = null
    private val existingSets = mutableListOf<ExerciseSet>()
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_record, container, false)
    }
    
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
    
    private suspend fun loadMovementTypes(view: View) {
        try {
            // 从仓库获取运动类型数据
            val movementTypes = movementTypeRepository.getAllMovementTypes()
            
            // 构建运动类型列表和映射
            val typeNames = mutableListOf<String>()
            movementTypes.forEach { type ->
                typeNames.add(type.name)
                movementTypeMap[type.name] = type.id
            }
            
            // 如果没有数据，使用默认运动类型
            if (typeNames.isEmpty()) {
                val defaultTypes = listOf("深蹲", "硬拉", "卧推", "引体向上", "划船", "俯卧撑", "跑步", "游泳", "自行车", "其他")
                typeNames.addAll(defaultTypes)
                // 设置默认ID
                defaultTypes.forEachIndexed { index, name ->
                    movementTypeMap[name] = (index + 1).toLong()
                }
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
    
    private suspend fun loadExerciseRecord(view: View) {
        try {
            val recordId = args.recordId
            val recordWithSets = exerciseRecordRepository.getExerciseRecordWithSets(recordId)
            
            if (recordWithSets != null) {
                currentRecord = recordWithSets.record
                existingSets.addAll(recordWithSets.sets)
                
                // 填充表单数据
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                view.findViewById<EditText>(R.id.edit_text_date).setText(dateFormat.format(recordWithSets.record.date))
                view.findViewById<EditText>(R.id.edit_text_duration).setText(recordWithSets.record.duration.toString())
                view.findViewById<EditText>(R.id.edit_text_calories).setText(recordWithSets.record.caloriesBurned.toString())
                view.findViewById<EditText>(R.id.edit_text_note).setText(recordWithSets.record.note)
                
                // 设置选中的运动类型
                val spinnerMovementType = view.findViewById<Spinner>(R.id.spinner_movement_type)
                val adapter = spinnerMovementType.adapter as ArrayAdapter<String>
                val position = adapter.getPosition(movementTypeMap.entries.find { it.value == recordWithSets.record.movementTypeId }?.key)
                if (position >= 0) {
                    spinnerMovementType.setSelection(position)
                }
                
                // 填充组数数据
                val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
                setsContainer.removeAllViews() // 清空现有视图
                
                recordWithSets.sets.forEach { set ->
                    addExerciseSet(view, set)
                }
                
                // 如果没有组数，添加一组空的
                if (recordWithSets.sets.isEmpty()) {
                    addExerciseSet(view)
                }
            } else {
                Toast.makeText(requireContext(), "未找到训练记录", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load exercise record", e)
            Toast.makeText(requireContext(), "加载训练记录失败", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }
    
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
    
    private fun updateSetNumbers(view: View) {
        val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
        // 更新所有组数的显示编号
        for (i in 0 until setsContainer.childCount) {
            val setView = setsContainer.getChildAt(i)
            val setNumberTextView = setView.findViewById<TextView>(R.id.text_view_set_number)
            setNumberTextView.text = "第${i + 1}组"
        }
    }
    
    private fun updateExerciseRecord(view: View) {
        val recordId = args.recordId
        
        // 收集表单数据
        val spinnerMovementType = view.findViewById<Spinner>(R.id.spinner_movement_type)
        val movementTypeName = spinnerMovementType.selectedItem.toString()
        val movementTypeId = movementTypeMap[movementTypeName] ?: 1L // 默认ID为1
        
        val dateEditText = view.findViewById<EditText>(R.id.edit_text_date)
        val dateString = dateEditText.text.toString()
        
        val durationEditText = view.findViewById<EditText>(R.id.edit_text_duration)
        val duration = durationEditText.text.toString().toIntOrNull() ?: 0
        
        val caloriesEditText = view.findViewById<EditText>(R.id.edit_text_calories)
        val calories = caloriesEditText.text.toString().toIntOrNull() ?: 0
        
        val noteEditText = view.findViewById<EditText>(R.id.edit_text_note)
        val note = noteEditText.text.toString()
        
        // 验证必填字段
        if (dateString.isEmpty()) {
            Toast.makeText(requireContext(), "请选择训练日期", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 转换日期格式
        val date = try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "日期格式错误", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 收集组数数据
        val exerciseSets = mutableListOf<ExerciseSet>()
        val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
        
        for (i in 0 until setsContainer.childCount) {
            val setView = setsContainer.getChildAt(i)
            val weightEditText = setView.findViewById<EditText>(R.id.edit_text_weight)
            val repsEditText = setView.findViewById<EditText>(R.id.edit_text_reps)
            
            val weight = weightEditText.text.toString().toDoubleOrNull() ?: 0.0
            val reps = repsEditText.text.toString().toIntOrNull() ?: 0
            
            if (weight > 0 && reps > 0) {
                // 查找是否有对应的现有组数（通过顺序匹配）
                val existingSet = existingSets.getOrNull(i)
                val set = if (existingSet != null) {
                    existingSet.copy(
                        weight = weight,
                        reps = reps,
                        setNumber = i + 1
                    )
                } else {
                    ExerciseSet(
                        recordId = recordId,
                        setNumber = i + 1,
                        weight = weight,
                        reps = reps
                    )
                }
                exerciseSets.add(set)
            }
        }
        
        // 创建更新后的训练记录
        val exerciseRecord = currentRecord?.copy(
            movementTypeId = movementTypeId,
            date = date,
            duration = duration,
            caloriesBurned = calories,
            note = note
        ) ?: run {
            Toast.makeText(requireContext(), "训练记录不存在", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 保存数据到数据库
        lifecycleScope.launch {
            try {
                // 更新训练记录和组数
                exerciseRecordRepository.updateExerciseRecordWithSets(exerciseRecord, exerciseSets)
                
                Toast.makeText(requireContext(), "训练记录更新成功", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update exercise record", e)
                Toast.makeText(requireContext(), "更新失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}