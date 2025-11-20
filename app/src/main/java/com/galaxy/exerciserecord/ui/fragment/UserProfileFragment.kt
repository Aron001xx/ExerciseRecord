package com.galaxy.exerciserecord.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.galaxy.exerciserecord.R

/**
 * 用户信息页面Fragment
 */
class UserProfileFragment : Fragment() {
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 加载用户信息页面布局
        return inflater.inflate(R.layout.fragment_user_profile, container, false)
    }
}