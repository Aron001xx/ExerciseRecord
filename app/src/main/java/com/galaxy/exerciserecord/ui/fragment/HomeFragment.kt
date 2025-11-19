package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.repository.RepositoryLocator
import com.galaxy.exerciserecord.repository.UserGoalRepository
import com.google.android.material.Doubleingactionbutton.DoubleingActionButton
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {
    
    private val exerciseRecordRepository by lazy {
        RepositoryLocator.instance.exerciseRecordRepository
    }
    
    @Inject
    lateinit var userGoalRepository: UserGoalRepository
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化数据
        lifecycleScope.launch {
            // 加载训练记录数据
            loadExerciseRecords()
            // 更新目标进度
            userGoalRepository.updateAllGoalsProgress()
        }
        
        // 设置添加按钮点击事件
        val fabAddRecord = view.findViewById<DoubleingActionButton>(R.id.fab_add_record)
        fabAddRecord.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addRecordFragment)
        }
        
        // 查找底部导航栏中的目标跟踪按钮并设置点击事件
        // 注意：实际应用中，这个按钮可能在底部导航栏或其他位置
        // 这里假设目标跟踪按钮在HomeFragment的某个位置
        try {
            val btnGoalTracking = view.findViewById<View>(R.id.btn_goal_tracking)
            btnGoalTracking?.setOnClickListener {
                findNavController().navigate(R.id.action_homeFragment_to_goalTrackingFragment)
            }
        } catch (e: Exception) {
            // 如果按钮不存在，暂时忽略错误
            // 实际应用中可能需要在底部导航栏中添加此按钮
        }
    }
    
    private suspend fun loadExerciseRecords() {
        // TODO: 实现加载训练记录的逻辑
        // 1. 从仓库获取数据
        // 2. 更新RecyclerView适配器
    }
}