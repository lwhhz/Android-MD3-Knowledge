package com.androidmd3.prism

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androidmd3.prism.ui.GalleryViewModel
import com.androidmd3.prism.ui.PrismApp
import com.androidmd3.prism.ui.theme.PrismTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GalleryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // edge-to-edge 是默认，不是可选项（android-ui-rules D4）
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            PrismTheme(
                dynamicColor = state.dynamicColor,
                expressiveMotion = state.expressiveMotion,
            ) {
                PrismApp(state = state, viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // 用户可能刚从系统设置里撤销授权：回前台只校验，不重扫。
        viewModel.checkPermissionOnResume()
    }
}
