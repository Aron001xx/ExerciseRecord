package com.galaxy.exerciserecord.ui.fragment

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.galaxy.exerciserecord.R
import com.galaxy.exerciserecord.databinding.FragmentSettingsBinding

class SettingsFragment : Fragment() {
    
    private lateinit var binding: FragmentSettingsBinding
    private lateinit var sharedPreferences: SharedPreferences
    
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
        binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // 初始化SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        
        // 加载已保存的设置
        loadSettings()
        
        // 设置个人信息项点击事件
        binding.settingUserProfile.setOnClickListener {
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
        binding.settingDataManagement.setOnClickListener {
            Toast.makeText(requireContext(), "数据管理功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 运动类型管理
        binding.settingMovementTypes.setOnClickListener {
            try {
                findNavController().navigate(R.id.action_settingsFragment_to_movementTypeManagementFragment)
            } catch (e: IllegalArgumentException) {
                Toast.makeText(requireContext(), "导航失败", Toast.LENGTH_SHORT).show()
            }
        }
        
        // 通知设置
        binding.settingNotification.setOnClickListener {
            Toast.makeText(requireContext(), "通知设置功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 通用设置
        binding.settingGeneral.setOnClickListener {
            Toast.makeText(requireContext(), "通用设置功能开发中...", Toast.LENGTH_SHORT).show()
        }
        
        // 关于应用
        binding.settingAbout.setOnClickListener {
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
            is Double -> editor.putDouble(key, value)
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