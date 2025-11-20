package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.repository.RepositoryLocator
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {
    
    private val repositoryLocator by lazy { RepositoryLocator.getInstance(requireContext()) }
    private val exerciseRecordRepository by lazy { repositoryLocator.exerciseRecordRepository }
    private val movementTypeRepository by lazy { repositoryLocator.movementTypeRepository }
    
    // 当前选中的日期
    private var selectedDate: Calendar = Calendar.getInstance()
    
    // 训练记录适配器
    private lateinit var exerciseRecordAdapter: ExerciseRecordAdapter
    
    // 模拟用户ID
    private val currentUserId = 1L
    
    // 视图引用
    private lateinit var recyclerViewExerciseRecords: RecyclerView
    private lateinit var textViewSelectedDate: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var buttonToday: Button
    private lateinit var textViewEmptyState: TextView
    private lateinit var fabAddRecord: FloatingActionButton
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化视图引用
        initViews(view)
        
        // 初始化RecyclerView
        initRecyclerView()
        
        // 设置日历相关功能
        initCalendar()
        
        // 设置添加按钮点击事件
        fabAddRecord.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addRecordFragment)
        }
        
        // 设置今日按钮点击事件
        buttonToday.setOnClickListener {
            // 重置为今天的日期
            selectedDate = Calendar.getInstance()
            calendarView.date = selectedDate.timeInMillis
            updateSelectedDateDisplay()
            loadExerciseRecordsByDate(selectedDate)
        }
    }
    
    /**
     * 初始化视图引用
     */
    private fun initViews(view: View) {
        recyclerViewExerciseRecords = view.findViewById(R.id.recycler_view_exercise_records)
        textViewSelectedDate = view.findViewById(R.id.text_view_selected_date)
        calendarView = view.findViewById(R.id.calendar_view)
        buttonToday = view.findViewById(R.id.button_today)
        textViewEmptyState = view.findViewById(R.id.text_view_empty_state)
        fabAddRecord = view.findViewById(R.id.fab_add_record)
    }
    
    /**
     * 初始化RecyclerView和适配器
     */
    private fun initRecyclerView() {
        exerciseRecordAdapter = ExerciseRecordAdapter()
        recyclerViewExerciseRecords.adapter = exerciseRecordAdapter
        recyclerViewExerciseRecords.layoutManager = LinearLayoutManager(context)
    }
    
    /**
     * 初始化日历功能
     */
    private fun initCalendar() {
        // 设置当前日期为默认选中日期
        updateSelectedDateDisplay()
        
        // 设置日历日期选择监听
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate.set(year, month, dayOfMonth)
            updateSelectedDateDisplay()
            loadExerciseRecordsByDate(selectedDate)
        }
        
        // 初始加载今天的训练记录
        loadExerciseRecordsByDate(selectedDate)
    }
    
    /**
     * 更新选中日期的显示
     */
    private fun updateSelectedDateDisplay() {
        val dateFormat = SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.getDefault())
        textViewSelectedDate.text = "当前选择: ${dateFormat.format(selectedDate.time)}"
    }
    
    /**
     * 根据选中的日期加载训练记录
     */
    private fun loadExerciseRecordsByDate(selectedDate: Calendar) {
        // 设置为当天的开始时间
        val startOfDay = Calendar.getInstance().apply {
            timeInMillis = selectedDate.timeInMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        // 设置为当天的结束时间
        val endOfDay = Calendar.getInstance().apply {
            timeInMillis = startOfDay
            add(Calendar.DAY_OF_YEAR, 1)
            add(Calendar.MILLISECOND, -1)
        }.timeInMillis
        
        // 加载该日期范围内的训练记录
        lifecycleScope.launch {
            val records = exerciseRecordRepository.getRecordsByDateRange(startOfDay, endOfDay)
            
            // 过滤出当前用户的记录
            val userRecords = records.filter { it.userId == currentUserId }
            
            // 更新适配器数据
            exerciseRecordAdapter.updateRecords(userRecords)
            
            // 如果没有记录，显示空状态提示
            if (userRecords.isEmpty()) {
                textViewEmptyState.visibility = View.VISIBLE
                recyclerViewExerciseRecords.visibility = View.GONE
            } else {
                textViewEmptyState.visibility = View.GONE
                recyclerViewExerciseRecords.visibility = View.VISIBLE
            }
        }
    }
    
    /**
     * 训练记录适配器
     */
    inner class ExerciseRecordAdapter : RecyclerView.Adapter<ExerciseRecordAdapter.ExerciseRecordViewHolder>() {
        
        private var exerciseRecords: List<ExerciseRecord> = emptyList()
        private val movementTypeNames = mutableMapOf<Long, String>()
        
        fun updateRecords(records: List<ExerciseRecord>) {
            exerciseRecords = records
            notifyDataSetChanged()
            loadMovementTypeNames()
        }
        
        private fun loadMovementTypeNames() {
            lifecycleScope.launch {
                // 加载所有运动类型名称
                val movementTypes = movementTypeRepository.getAllMovementTypes()
                movementTypes.forEach { type ->
                    movementTypeNames[type.id] = type.name
                }
                notifyDataSetChanged()
            }
        }
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExerciseRecordViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_exercise_record, parent, false)
            return ExerciseRecordViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ExerciseRecordViewHolder, position: Int) {
            val record = exerciseRecords[position]
            holder.bind(record)
        }
        
        override fun getItemCount(): Int = exerciseRecords.size
        
        inner class ExerciseRecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            fun bind(record: ExerciseRecord) {
                // 设置训练类型名称
                val movementTypeName = movementTypeNames[record.movementTypeId] ?: "未知运动"
                val textViewMovementType = itemView.findViewById<TextView>(R.id.text_view_movement_type)
                val textViewRecordDate = itemView.findViewById<TextView>(R.id.text_view_record_date)
                val textViewDuration = itemView.findViewById<TextView>(R.id.text_view_duration)
                val textViewCalories = itemView.findViewById<TextView>(R.id.text_view_calories)
                val textViewSets = itemView.findViewById<TextView>(R.id.text_view_sets)
                val textViewWeight = itemView.findViewById<TextView>(R.id.text_view_weight)
                val textViewNote = itemView.findViewById<TextView>(R.id.text_view_note)
                
                textViewMovementType.text = movementTypeName
                
                // 设置日期和时间
                val dateTimeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                textViewRecordDate.text = dateTimeFormat.format(Date(record.startTime))
                
                // 设置训练时长
                textViewDuration.text = "${record.duration}分钟"
                
                // 设置消耗卡路里
                textViewCalories.text = "${record.caloriesBurned}卡路里"
                
                // 设置组数和重量（如果有的话）
                lifecycleScope.launch {
                    val sets = exerciseRecordRepository.getExerciseSetsByRecordIdSync(record.id)
                    if (sets.isNotEmpty()) {
                        // 简单显示组数
                        textViewSets.text = "组数: ${sets.size}"
                        // 如果有重量信息，显示平均重量
                        val totalWeight = sets.sumOf { it.weight?.toDouble() ?: 0.0 }
                        val avgWeight = totalWeight / sets.size
                        textViewWeight.text = "平均重量: ${avgWeight}kg"
                    }
                }
                
                // 设置备注
                if (record.notes.isNullOrEmpty()) {
                    textViewNote.visibility = View.GONE
                } else {
                    textViewNote.text = record.notes
                    textViewNote.visibility = View.VISIBLE
                }
                
                // 设置点击事件，跳转到编辑页面
                itemView.setOnClickListener {
                    // 使用Intent传递数据而不是Directions
                    val bundle = Bundle()
                    bundle.putLong("recordId", record.id)
                    findNavController().navigate(R.id.action_homeFragment_to_editRecordFragment, bundle)
                }
            }
        }
    }
}