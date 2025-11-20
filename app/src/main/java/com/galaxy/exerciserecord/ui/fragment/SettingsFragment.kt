package com.galaxy.exerciserecord.ui.fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.galaxy.exerciserecord.R

class SettingsFragment : Fragment() {
    
    private lateinit var rootView: View
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var settingUserProfile: LinearLayout
    private lateinit var settingDataManagement: LinearLayout
    private lateinit var settingMovementTypes: LinearLayout
    private lateinit var settingNotification: LinearLayout
    private lateinit var settingGeneral: LinearLayout
    private lateinit var settingAbout: LinearLayout
    
    // 设置相关的键名
    companion object {
        const val PREF_NAME = "exercise_record_settings"
        const val KEY_USER_NAME = "user_name"
        const val KEY_DEFAULT_DURATION = "default_duration"
        const val KEY_TRAINING_REMINDER_ENABLED = "training_reminder_enabled"
        const val KEY_ACHIEVEMENT_NOTIFICATION_ENABLED = "achievement_notification_enabled"
        const val KEY_THEME_MODE = "theme_mode"
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false)
        return rootView
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化视图
        initViews()
        
        // 初始化SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        
        // 加载已保存的设置
        loadSettings()
        
        // 设置个人信息项点击事件
        settingUserProfile.setOnClickListener {
            try {
                findNavController().navigate(R.id.userProfileFragment)
            } catch (e: IllegalArgumentException) {
                // 如果导航目标不存在，显示提示
                Toast.makeText(requireContext(), "个人信息设置功能开发中...", Toast.LENGTH_SHORT).show()
            }
        }
        
        // 设置其他选项点击事件
        setupSettingOptions()
    }
    
    /**
     * 初始化视图
     */
    private fun initViews() {
        settingUserProfile = rootView.findViewById(R.id.setting_user_profile) ?: createSettingLayout("个人信息")
        settingDataManagement = rootView.findViewById(R.id.setting_data_management) ?: createSettingLayout("数据管理")
        settingMovementTypes = rootView.findViewById(R.id.setting_movement_types) ?: createSettingLayout("运动类型")
        settingNotification = rootView.findViewById(R.id.setting_notification) ?: createSettingLayout("通知设置")
        settingGeneral = rootView.findViewById(R.id.setting_general) ?: createSettingLayout("通用设置")
        settingAbout = rootView.findViewById(R.id.setting_about) ?: createSettingLayout("关于应用")
        
        // 设置其他选项点击事件
        setupSettingOptions()
    }
    
    /**
     * 创建默认的设置项布局
     */
    private fun createSettingLayout(title: String): LinearLayout {
        val layout = LinearLayout(requireContext())
        layout.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        return layout
    }
    
    /**
     * 加载已保存的设置
     */
    private fun loadSettings() {
        // 在这里可以加载更多的设置项
        // 例如：默认训练时长、主题设置等
    }
    
    /**
     * 设置其他选项点击事件
     */
    private fun setupSettingOptions() {
        // 数据管理设置
        settingDataManagement.setOnClickListener {
            Toast.makeText(requireContext(), "数据管理功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 运动类型管理
        settingMovementTypes.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_settingsFragment_to_movementTypeManagementFragment)
            } catch (e: IllegalArgumentException) {
                Toast.makeText(requireContext(), "导航失败", Toast.LENGTH_SHORT).show()
            }
        }
        
        // 通知设置
        settingNotification.setOnClickListener {
            Toast.makeText(requireContext(), "通知设置功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 通用设置
        settingGeneral.setOnClickListener {
            Toast.makeText(requireContext(), "通用设置功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 关于应用
        settingAbout.setOnClickListener {
            Toast.makeText(requireContext(), "关于应用功能开发中...", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * 保存设置
     */
    private fun saveSetting(key: String, value: Any) {
        val editor = sharedPreferences.edit()
        when (value) {
            is String -> editor.putString(key, value)
            is Int -> editor.putInt(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Long -> editor.putLong(key, value)
            is Double -> editor.putFloat(key, value.toFloat()) // SharedPreferences不支持Double类型，转换为Float
        }
        editor.apply()
    }
    
    /**
     * 获取字符串设置
     */
    private fun getStringSetting(key: String, defaultValue: String = ""): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }
    
    /**
     * 获取整型设置
     */
    private fun getIntSetting(key: String, defaultValue: Int = 0): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }
    
    /**
     * 获取布尔型设置
     */
    private fun getBooleanSetting(key: String, defaultValue: Boolean = false): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }
}