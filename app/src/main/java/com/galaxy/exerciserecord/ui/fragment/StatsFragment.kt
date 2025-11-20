package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.model.ExerciseRecord
import com.galaxy.exerciserecord.repository.RepositoryLocator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.collections.ArrayList

class StatsFragment : Fragment() {
    private lateinit var rootView: View
    private lateinit var buttonWeek: Button
    private lateinit var buttonMonth: Button
    private lateinit var buttonYear: Button
    private lateinit var buttonAll: Button
    private lateinit var textViewTotalWorkouts: TextView
    private lateinit var textViewTotalDuration: TextView
    private lateinit var textViewTotalCalories: TextView
    private lateinit var textViewAverageFrequency: TextView
    
    private val repositoryLocator by lazy {
        RepositoryLocator.getInstance(requireContext())
    }
    
    private lateinit var durationChart: BarChart
    private lateinit var caloriesChart: LineChart
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_stats, container, false)
        return rootView
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化视图引用
        buttonWeek = rootView.findViewById(R.id.button_week)
        buttonMonth = rootView.findViewById(R.id.button_month)
        buttonYear = rootView.findViewById(R.id.button_year)
        buttonAll = rootView.findViewById(R.id.button_all)
        textViewTotalWorkouts = rootView.findViewById(R.id.text_view_total_workouts)
        textViewTotalDuration = rootView.findViewById(R.id.text_view_total_duration)
        textViewTotalCalories = rootView.findViewById(R.id.text_view_total_calories)
        textViewAverageFrequency = rootView.findViewById(R.id.text_view_average_frequency)
        
        // 初始化图表
        initCharts()
        
        // 设置周期选择按钮点击事件
        setupPeriodButtons()
        
        // 默认加载本周数据
        loadStatsForCurrentWeek()
    }
    
    private fun initCharts() {
        // 初始化训练时长柱状图
        durationChart = rootView.findViewById(R.id.durationChart)
        durationChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDrawGridBackground(false)
            setPinchZoom(true)
            setScaleEnabled(true)
            
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            
            axisLeft.granularity = 1f
            axisRight.isEnabled = false
        }
        
        // 初始化卡路里折线图
        caloriesChart = rootView.findViewById(R.id.caloriesChart)
        caloriesChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            setDrawGridBackground(false)
            setPinchZoom(true)
            setScaleEnabled(true)
            
            xAxis.position = XAxis.XAxisPosition.BOTTOM
            xAxis.granularity = 1f
            xAxis.setDrawGridLines(false)
            
            axisLeft.granularity = 1f
            axisRight.isEnabled = false
        }
    }
    
    private fun setupPeriodButtons() {
        buttonWeek.setOnClickListener {
            setActiveButton(it)
            loadStatsForCurrentWeek()
        }
        
        buttonMonth.setOnClickListener {
            setActiveButton(it)
            loadStatsForCurrentMonth()
        }
        
        buttonYear.setOnClickListener {
            setActiveButton(it)
            loadStatsForCurrentYear()
        }
        
        // 为全部按钮添加点击事件（目前暂未实现对应逻辑）
        buttonAll.setOnClickListener {
            setActiveButton(it)
            // 可以添加加载全部数据的逻辑
            Toast.makeText(requireContext(), "全部数据功能开发中", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun setActiveButton(view: View) {
        // 重置所有按钮状态
        buttonWeek.setBackgroundColor(resources.getColor(R.color.light_gray, null))
        buttonMonth.setBackgroundColor(resources.getColor(R.color.light_gray, null))
        buttonYear.setBackgroundColor(resources.getColor(R.color.light_gray, null))
        buttonAll.setBackgroundColor(resources.getColor(R.color.light_gray, null))
        
        // 设置选中按钮状态
        try {
            view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.primary_color))
        } catch (e: Exception) {
            // 如果primary_color不存在，使用默认颜色
            view.setBackgroundColor(android.graphics.Color.BLUE)
        }
    }
    
    private fun loadStatsForCurrentWeek() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            val today = calendar.time
            
            // 设置为本周的第一天（周日）
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            val startDate = calendar.time
            
            // 设置为本周的最后一天（周六）
            calendar.add(Calendar.DAY_OF_WEEK, 6)
            val endDate = calendar.time
            
            loadAndDisplayStats(startDate, endDate, "week")
        }
    }
    
    private fun loadStatsForCurrentMonth() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            
            // 设置为本月第一天
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            val startDate = calendar.time
            
            // 设置为本月最后一天
            calendar.add(Calendar.MONTH, 1)
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            val endDate = calendar.time
            
            loadAndDisplayStats(startDate, endDate, "month")
        }
    }
    
    private fun loadStatsForCurrentYear() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            
            // 设置为本年第一天
            calendar.set(Calendar.DAY_OF_YEAR, 1)
            val startDate = calendar.time
            
            // 设置为本年最后一天
            calendar.set(Calendar.DAY_OF_YEAR, calendar.getActualMaximum(Calendar.DAY_OF_YEAR))
            val endDate = calendar.time
            
            loadAndDisplayStats(startDate, endDate, "year")
        }
    }
    
    private suspend fun loadAndDisplayStats(startDate: Date, endDate: Date, periodType: String) {
        // 目前使用固定用户ID 1，后续应从用户会话中获取
        val userId = 1L
        
        // 尝试使用已有的suspend方法获取数据
        // 由于ExerciseRecordRepository接口已经定义了getRecordsByDateRange方法，我们先使用这个
        val exerciseRecords = try {
            repositoryLocator.exerciseRecordRepository.getRecordsByDateRange(startDate.time, endDate.time)
        } catch (e: Exception) {
            // 如果方法不存在或调用失败，使用空列表
            emptyList()
        }
        
        // 计算统计数据
        val totalRecords = exerciseRecords.size
        // 将毫秒转换为分钟
        val totalDurationMinutes = exerciseRecords.sumOf { it.duration } / 60000
        val totalCalories = exerciseRecords.sumOf { it.caloriesBurned ?: 0 }
        val daysInPeriod = calculateDaysBetween(startDate, endDate)
        val averageFrequency = if (daysInPeriod > 0) totalRecords.toDouble() / daysInPeriod else 0f
        
        // 更新UI
        textViewTotalWorkouts.text = totalRecords.toString()
        // 直接设置格式化文本，避免未解析的资源引用
        textViewTotalDuration.text = "${totalDurationMinutes} 分钟"
        textViewTotalCalories.text = "${totalCalories} 千卡"
        textViewAverageFrequency.text = String.format("%.1f 次/天", averageFrequency)
        
        // 检查是否有数据
        if (exerciseRecords.isEmpty()) {
            requireActivity().runOnUiThread {
                Toast.makeText(requireContext(), "当前时间段内没有训练记录", Toast.LENGTH_SHORT).show()
            }
        }
        
        // 根据周期类型准备图表数据
        when (periodType) {
            "week" -> prepareWeeklyCharts(exerciseRecords, startDate)
            "month" -> prepareMonthlyCharts(exerciseRecords, startDate, endDate)
            "year" -> prepareYearlyCharts(exerciseRecords)
        }
    }
    
    private fun prepareWeeklyCharts(records: List<ExerciseRecord>, startDate: Date) {
        val calendar = Calendar.getInstance()
        calendar.time = startDate

        // 准备日期标签（周日到周六）
        val dateLabels = arrayListOf<String>()
        val durationEntries = arrayListOf<BarEntry>()
        val caloriesEntries = arrayListOf<Entry>()

        // 创建每周数据映射，提高性能
        val weeklyData = mutableMapOf<String, Pair<Int, Int>>() // 日期 -> (总时长, 总卡路里)
        
        // 预处理数据
        for (record in records) {
            val recordCalendar = Calendar.getInstance()
            recordCalendar.timeInMillis = record.startTime
            val dateKey = recordCalendar.get(Calendar.DAY_OF_WEEK)
            
            // 计算实际时长（使用duration属性）
            val actualDuration = record.duration
            
            val existing = weeklyData.getOrDefault(dateKey.toString(), Pair(0, 0))
            weeklyData[dateKey.toString()] = Pair(
                existing.first + (actualDuration / 60000).toInt(), // 转换为分钟
                existing.second + (record.caloriesBurned ?: 0)
            )
        }

        // 初始化每日数据
        for (i in 0..6) {
            val currentDate = calendar.time
            val dateStr = SimpleDateFormat("MM/dd", Locale.getDefault()).format(currentDate)
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            dateLabels.add(dateStr)

            // 从预处理的映射中获取数据
            val dayData = weeklyData.getOrDefault(dayOfWeek.toString(), Pair(0, 0))

            durationEntries.add(BarEntry(i.toFloat(), dayData.first.toFloat()))
            caloriesEntries.add(Entry(i.toFloat(), dayData.second.toFloat()))

            // 前进一天
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        
        // 设置图表数据
        updateDurationChart(durationEntries, dateLabels)
        updateCaloriesChart(caloriesEntries, dateLabels)
    }
    
    private fun prepareMonthlyCharts(records: List<ExerciseRecord>, startDate: Date, endDate: Date) {
        val calendar = Calendar.getInstance()
        calendar.time = startDate

        // 准备数据
        val dateLabels = arrayListOf<String>()
        val durationEntries = arrayListOf<BarEntry>()
        val caloriesEntries = arrayListOf<Entry>()

        var pointIndex = 0
        var dayIndex = 0

        // 按月聚合数据
        val monthlyData = mutableMapOf<Int, Pair<Int, Int>>() // 月份日期 -> (总时长, 总卡路里)
        
        // 初始化每月数据
        for (record in records) {
            val recordCalendar = Calendar.getInstance()
            recordCalendar.timeInMillis = record.startTime
            val dayOfMonth = recordCalendar.get(Calendar.DAY_OF_MONTH)
            
            val existing = monthlyData.getOrDefault(dayOfMonth, Pair(0, 0))
            monthlyData[dayOfMonth] = Pair(
                existing.first + (record.duration / 60000).toInt(), // 转换为分钟
                existing.second + (record.caloriesBurned ?: 0)
            )
        }
        
        // 每3天显示一个数据点
        while (calendar.time.before(endDate) || isSameDay(calendar.timeInMillis, endDate.time)) {
            // 每3天一个数据点
            if (dayIndex % 3 == 0 || calendar.timeInMillis == endDate.time) {
                val currentDate = calendar.time
                val dateStr = SimpleDateFormat("MM/dd", Locale.getDefault()).format(currentDate)
                dateLabels.add(dateStr)
                
                val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
                val data = monthlyData.getOrDefault(dayOfMonth, Pair(0, 0))
                
                durationEntries.add(BarEntry(pointIndex.toFloat(), data.first.toFloat()))
                caloriesEntries.add(Entry(pointIndex.toFloat(), data.second.toFloat()))
                pointIndex++
            }

            // 前进一天
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            dayIndex++
        }
        
        // 设置图表数据
        updateDurationChart(durationEntries, dateLabels)
        updateCaloriesChart(caloriesEntries, dateLabels)
    }
    
    private fun prepareYearlyCharts(records: List<ExerciseRecord>) {
        val monthLabels = arrayListOf("1月", "2月", "3月", "4月", "5月", "6月", 
            "7月", "8月", "9月", "10月", "11月", "12月")
        val durationEntries = arrayListOf<BarEntry>()
        val caloriesEntries = arrayListOf<Entry>()
        
        // 创建月度数据映射，提高性能
        val monthlyData = mutableMapOf<Int, Pair<Int, Int>>() // 月份 -> (总时长, 总卡路里)
        
        // 预处理数据
        for (record in records) {
            val recordCalendar = Calendar.getInstance()
            recordCalendar.timeInMillis = record.startTime
            val month = recordCalendar.get(Calendar.MONTH)
            
            // 使用duration属性而非不存在的durationMinutes
            val actualDuration = record.duration
            
            val existing = monthlyData.getOrDefault(month, Pair(0, 0))
            monthlyData[month] = Pair(
                existing.first + (actualDuration / 60000).toInt(), // 转换为分钟
                existing.second + (record.caloriesBurned ?: 0)
            )
        }

        // 初始化每月数据
        for (month in 0..11) {
            // 从预处理的映射中获取数据
            val monthData = monthlyData.getOrDefault(month, Pair(0, 0))

            durationEntries.add(BarEntry(month.toFloat(), monthData.first.toFloat()))
            caloriesEntries.add(Entry(month.toFloat(), monthData.second.toFloat()))
        }
        
        // 设置图表数据
        updateDurationChart(durationEntries, monthLabels)
        updateCaloriesChart(caloriesEntries, monthLabels)
    }
    
    private fun updateDurationChart(entries: ArrayList<BarEntry>, labels: ArrayList<String>) {
        requireActivity().runOnUiThread {
            // 检查数据是否为空
            if (entries.isEmpty() || labels.isEmpty()) {
                return@runOnUiThread
            }
            
            try {
                val dataSet = BarDataSet(entries, "训练时长（分钟）")
                dataSet.color = ContextCompat.getColor(requireContext(), R.color.primary_color)
                dataSet.valueTextColor = resources.getColor(R.color.black, null)
                dataSet.valueTextSize = 12f
                
                val data = BarData(dataSet)
                durationChart.data = data
                
                // 设置X轴
                durationChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                durationChart.xAxis.setLabelCount(labels.size.coerceAtMost(7), true) // 限制最多显示7个标签，避免重叠
                durationChart.xAxis.granularity = 1f
                durationChart.xAxis.labelRotationAngle = -45f
                durationChart.xAxis.textSize = 10f
                
                // 设置Y轴
                durationChart.axisLeft.granularity = 1f
                
                // 隐藏图例
                durationChart.legend.isEnabled = false
                
                // 设置动画
                durationChart.animateY(1000)
                
                durationChart.invalidate() // 刷新图表
            } catch (e: Exception) {
                Log.e("StatsFragment", "Error updating duration chart: ${e.message}")
            }
        }
    }
    
    private fun updateCaloriesChart(entries: ArrayList<Entry>, labels: ArrayList<String>) {
        requireActivity().runOnUiThread {
            // 检查数据是否为空
            if (entries.isEmpty() || labels.isEmpty()) {
                return@runOnUiThread
            }
            
            try {
                val dataSet = LineDataSet(entries, "消耗卡路里")
                dataSet.color = ContextCompat.getColor(requireContext(), R.color.secondary_color)
                dataSet.valueTextColor = resources.getColor(R.color.black, null)
                dataSet.valueTextSize = 12f
                dataSet.lineWidth = 2f
                dataSet.circleRadius = 4f
                dataSet.setDrawCircleHole(false)
                dataSet.setCircleColor(dataSet.color)
                dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
                
                val data = LineData(dataSet)
                caloriesChart.data = data
                
                // 设置X轴
                caloriesChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                caloriesChart.xAxis.setLabelCount(labels.size.coerceAtMost(7), true) // 限制最多显示7个标签，避免重叠
                caloriesChart.xAxis.granularity = 1f
                caloriesChart.xAxis.labelRotationAngle = -45f
                caloriesChart.xAxis.textSize = 10f
                
                // 设置Y轴
                caloriesChart.axisLeft.granularity = 10f
                
                // 隐藏图例
                caloriesChart.legend.isEnabled = false
                
                // 设置动画
                caloriesChart.animateY(1000)
                
                caloriesChart.invalidate() // 刷新图表
            } catch (e: Exception) {
                Log.e("StatsFragment", "Error updating calories chart: ${e.message}")
            }
        }
    }
    
    private fun calculateDaysBetween(startDate: Date, endDate: Date): Int {
        val diffTime = endDate.time - startDate.time
        return (diffTime / (1000 * 60 * 60 * 24)).toInt() + 1 // +1 包含起始日期
    }
    
    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance()
        val cal2 = Calendar.getInstance()
        cal1.timeInMillis = time1
        cal2.timeInMillis = time2
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        // 无需清理findViewById引用
    }
}