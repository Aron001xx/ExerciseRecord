package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.databinding.FragmentGoalTrackingBinding
import com.galaxy.exerciserecord.model.UserGoal
import com.galaxy.exerciserecord.repository.UserGoalRepository
import com.galaxy.exerciserecord.viewmodel.UserGoalViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 用户目标跟踪Fragment
 * 展示和管理用户的运动目标
 */
@AndroidEntryPoint
class GoalTrackingFragment : Fragment() {
    
    private var _binding: FragmentGoalTrackingBinding? = null
    private val binding get() = _binding!!
    
    @Inject
    lateinit var userGoalRepository: UserGoalRepository
    
    private lateinit var viewModel: UserGoalViewModel
    private lateinit var activeGoalsAdapter: GoalAdapter
    private lateinit var completedGoalsAdapter: GoalAdapter
    private lateinit var expiredGoalsAdapter: GoalAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentGoalTrackingBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化ViewModel
        viewModel = ViewModelProvider(this)[UserGoalViewModel::class.java]
        
        // 初始化适配器
        activeGoalsAdapter = GoalAdapter(emptyList())
        completedGoalsAdapter = GoalAdapter(emptyList())
        expiredGoalsAdapter = GoalAdapter(emptyList())
        
        // 设置RecyclerView
        setupRecyclerView(binding.rvActiveGoals, activeGoalsAdapter)
        setupRecyclerView(binding.rvCompletedGoals, completedGoalsAdapter)
        setupRecyclerView(binding.rvExpiredGoals, expiredGoalsAdapter)
        
        // 初始化观察器
        observeViewModel()
        
        // 更新目标进度
        viewModel.updateAllGoalsProgress()
        
        // 设置添加目标按钮点击事件
        binding.btnAddGoal.setOnClickListener {
            showAddGoalDialog()
        }
    }
    
    private fun setupRecyclerView(recyclerView: RecyclerView, adapter: GoalAdapter) {
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        adapter.setOnItemClickListener { goal ->
            showGoalDetailsDialog(goal)
        }
    }
    
    private fun observeViewModel() {
        viewModel.activeGoals.observe(viewLifecycleOwner, Observer { goals ->
            activeGoalsAdapter.updateGoals(goals)
            binding.emptyActiveGoals.visibility = if (goals.isEmpty()) View.VISIBLE else View.GONE
        })
        
        viewModel.completedGoals.observe(viewLifecycleOwner, Observer { goals ->
            completedGoalsAdapter.updateGoals(goals)
            binding.emptyCompletedGoals.visibility = if (goals.isEmpty()) View.VISIBLE else View.GONE
        })
        
        viewModel.expiredGoals.observe(viewLifecycleOwner, Observer { goals ->
            expiredGoalsAdapter.updateGoals(goals)
            binding.emptyExpiredGoals.visibility = if (goals.isEmpty()) View.VISIBLE else View.GONE
        })
    }
    
    private fun showAddGoalDialog() {
        // 这里将在后续实现添加目标对话框
        // 暂时显示Toast提示
        Toast.makeText(requireContext(), "添加目标功能开发中...", Toast.LENGTH_SHORT).show()
    }
    
    private fun showGoalDetailsDialog(goal: UserGoal) {
        // 这里将在后续实现目标详情对话框
        // 暂时显示Toast提示
        Toast.makeText(requireContext(), "目标详情：${goal.getGoalTypeDisplayName()}", Toast.LENGTH_SHORT).show()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

/**
 * 目标列表适配器
 */
class GoalAdapter(
    private var goals: List<UserGoal>
) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {
    
    private var onItemClickListener: ((UserGoal) -> Unit)? = null
    
    fun setOnItemClickListener(listener: (UserGoal) -> Unit) {
        this.onItemClickListener = listener
    }
    
    fun updateGoals(newGoals: List<UserGoal>) {
        this.goals = newGoals
        notifyDataSetChanged()
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_goal, parent, false)
        return GoalViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val goal = goals[position]
        holder.bind(goal)
    }
    
    override fun getItemCount(): Int = goals.size
    
    inner class GoalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val binding = ItemGoalBinding.bind(itemView)
        
        fun bind(goal: UserGoal) {
            binding.tvGoalType.text = goal.getGoalTypeDisplayName()
            binding.tvGoalProgress.text = "${goal.getFormattedCurrentValue()} / ${goal.getFormattedTargetValue()} ${goal.getTargetUnitDisplayName()}"
            binding.progressBar.progress = goal.getProgressPercentage().toInt()
            binding.tvProgressPercentage.text = "${goal.getProgressPercentage().toInt()}%"
            
            // 根据目标状态设置不同的颜色
            if (goal.isCompleted) {
                binding.progressBar.progressDrawable = itemView.context.getDrawable(R.drawable.progress_bar_completed)
            } else if (goal.isExpired()) {
                binding.progressBar.progressDrawable = itemView.context.getDrawable(R.drawable.progress_bar_expired)
            } else {
                binding.progressBar.progressDrawable = itemView.context.getDrawable(R.drawable.progress_bar_active)
            }
            
            itemView.setOnClickListener {
                onItemClickListener?.invoke(goal)
            }
        }
    }
}