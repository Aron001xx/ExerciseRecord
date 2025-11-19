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
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.model.ExerciseSet
import com.galaxy.exerciserecord.repository.ExerciseRecordRepository
import com.galaxy.exerciserecord.repository.MovementTypeRepository
import com.galaxy.exerciserecord.repository.RepositoryLocator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.getValue

class AddRecordFragment : Fragment() {
    private val TAG = "AddRecordFragment"
    
    private val exerciseRecordRepository by lazy<ExerciseRecordRepository> {
        RepositoryLocator.getInstance(requireContext()).exerciseRecordRepository
    }
    
    private val movementTypeRepository by lazy<MovementTypeRepository> {
        RepositoryLocator.getInstance(requireContext()).movementTypeRepository
    }
    
    // 运动类型映射，用于存储名称和ID的对应关系
    private val movementTypeMap = mutableMapOf<String, Long>()
    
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
        
        // 设置日期为当前日期
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        view.findViewById<EditText>(R.id.edit_text_date).setText(currentDate)
        
        // 加载运动类型数据
        lifecycleScope.launch {
            loadMovementTypes(view)
        }
        
        // 默认添加一组
        addExerciseSet(view)
    }
    
    private fun initUI(view: View) {
        // 设置保存按钮点击事件
        view.findViewById<Button>(R.id.button_save).setOnClickListener {
            saveExerciseRecord(view)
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
            
            // 使用默认运动类型
            val defaultTypes = listOf("深蹲", "硬拉", "卧推", "引体向上", "划船", "俯卧撑", "跑步", "游泳", "自行车", "其他")
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, defaultTypes)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            view.findViewById<Spinner>(R.id.spinner_movement_type).adapter = adapter
            
            // 设置默认ID
            defaultTypes.forEachIndexed { index, name ->
                movementTypeMap[name] = (index + 1).toLong()
            }
        }
    }
    
    private fun showDatePicker(view: View) {
        val currentDate = Calendar.getInstance()
        val year = currentDate.get(Calendar.YEAR)
        val month = currentDate.get(Calendar.MONTH)
        val day = currentDate.get(Calendar.DAY_OF_MONTH)
        
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = "$selectedYear-${selectedMonth + 1}-${if (selectedDay < 10) "0$selectedDay" else selectedDay}"
                view.findViewById<EditText>(R.id.edit_text_date).setText(formattedDate)
            },
            year, month, day
        )
        
        datePickerDialog.show()
    }
    
    private fun addExerciseSet(view: View) {
        val setsContainer = view.findViewById<LinearLayout>(R.id.linear_layout_sets_container)
        val setNumber = setsContainer.childCount + 1
        val setView = LayoutInflater.from(requireContext()).inflate(R.layout.item_exercise_set, null)
        
        // 设置组数文本
        val setNumberTextView = setView.findViewById<TextView>(R.id.text_view_set_number)
        setNumberTextView.text = "第${setNumber}组"
        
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
    
    private fun saveExerciseRecord(view: View) {
        // 收集表单数据
        val spinnerMovementType = view.findViewById<Spinner>(R.id.spinner_movement_type)
        val movementTypeName = spinnerMovementType.selectedItem.toString()
        val movementTypeId = movementTypeMap[movementTypeName] ?: 1L // 默认ID为1
        
        val dateEditText = view.findViewById<EditText>(R.id.edit_text_date)
        val dateString = dateEditText.text.toString()
        
        val durationEditText = view.findViewById<EditText>(R.id.edit_text_duration)
        val duration = durationEditText.text.toString().toLongOrNull() ?: 0
        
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
                exerciseSets.add(ExerciseSet(
                    exerciseRecordId = 0, // 将在保存时自动设置
                    setNumber = i + 1,
                    weight = weight,
                    repetitions = reps
                ))
            }
        }
        
        // 创建训练记录
        // 将日期转换为当天的开始时间
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTime = calendar.timeInMillis
        
        // 结束时间为开始时间加上训练持续时间
        val endTime = startTime + (duration * 60 * 1000) // 假设duration是分钟，转换为毫秒
        
        val exerciseRecord = ExerciseRecord(
            userId = 1L, // 假设当前用户ID为1
            movementTypeId = movementTypeId,
            startTime = startTime,
            endTime = endTime,
            duration = duration * 60 * 1000, // 转换为毫秒
            caloriesBurned = calories,
            notes = note
        )
        
        // 保存数据到数据库
        lifecycleScope.launch {
            try {
                // 保存训练记录和组数
                exerciseRecordRepository.insertExerciseRecordWithSets(exerciseRecord, exerciseSets)
                
                Toast.makeText(requireContext(), "训练记录保存成功", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save exercise record", e)
                Toast.makeText(requireContext(), "保存失败: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}