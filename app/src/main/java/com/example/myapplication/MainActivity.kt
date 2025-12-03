package com.example.myapplication

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.widget.Toast
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private var stepCount by mutableStateOf(0)
    private var isMonitoring by mutableStateOf(false)
    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null
    private var initialStepCount = 0
    private var userStartedMonitoring = false  // 记录用户是否启动过监测
    
    private val stepSensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            event?.let {
                if (it.sensor.type == Sensor.TYPE_STEP_COUNTER) {
                    val currentTotalSteps = it.values[0].toInt()
                    
                    // 如果是第一次获取步数，记录初始值
                    if (initialStepCount == 0) {
                        initialStepCount = currentTotalSteps
                        Log.d("StepCounter", "首次获取步数，初始步数: $initialStepCount")
                    }
                    
                    // 计算当日步数 = 当前总步数 - 初始步数
                    val newStepCount = currentTotalSteps - initialStepCount
                    
                    // 只有当步数有变化时才记录日志，避免过多日志
                    if (newStepCount != stepCount) {
                        stepCount = newStepCount
                        Log.d("StepCounter", "步数更新 - 总步数: $currentTotalSteps, 当日步数: $stepCount, 距离目标: ${6666 - stepCount}步")
                    }
                    
                    // 检查是否达到6666步
                    if (stepCount >= 6666) {
                        Log.i("StepCounter", "🎉 达到目标步数6666步！触发抽奖提醒")
                        showLotteryReminder()
                    }
                }
            }
        }
        
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // 精度变化处理
        }
    }
    
    private val activityPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.i("StepCounter", "活动识别权限已授予，开始步数监测")
            startStepMonitoring()
        } else {
            Log.w("StepCounter", "活动识别权限被拒绝，无法监测步数")
            Toast.makeText(this, "需要活动识别权限才能监测步数", Toast.LENGTH_LONG).show()
        }
    }
    
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Log.i("StepCounter", "通知权限已授予")
        } else {
            Log.w("StepCounter", "通知权限被拒绝，无法显示通知")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        Log.d("StepCounter", "应用启动，初始化传感器管理器")
        
        try {
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        } catch (e: SecurityException) {
            Log.w("StepCounter", "缺少权限，无法获取传感器服务: ${e.message}")
            sensorManager = null
        }
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        
        if (stepSensor != null) {
            Log.d("StepCounter", "找到步数传感器: ${stepSensor?.name ?: "未知传感器"}")
        } else {
            Log.w("StepCounter", "设备不支持步数传感器")
        }
        
        // 创建通知渠道
        createNotificationChannel()
        Log.d("StepCounter", "通知渠道创建完成")
        
        // 请求通知权限（Android 13+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {
                Log.d("StepCounter", "请求通知权限")
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        setContent {
            MyApplicationTheme {
                StepCounterApp(
                    stepCount = stepCount,
                    isMonitoring = isMonitoring,
                    onStartMonitoring = { checkPermissionAndStart() }
                )
            }
        }
        
        Log.d("StepCounter", "UI界面设置完成，应用启动完成")
        Log.d("StepCounter", "应用启动完成，等待用户点击开始监测按钮")
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "step_counter_channel",
                "步数监测提醒",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "步数达到目标时的提醒通知"
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun checkPermissionAndStart() {
        Log.d("StepCounter", "用户点击开始监测按钮，检查活动识别权限")
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED -> {
                Log.d("StepCounter", "权限已授予，开始步数监测")
                startStepMonitoring()
            }
            else -> {
                Log.d("StepCounter", "请求活动识别权限")
                activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }
    }
    
    private fun startStepMonitoring() {
        Log.d("StepCounter", "开始步数监测，检查传感器状态")
        if (stepSensor != null && sensorManager != null) {
            // 检查权限并处理可能的SecurityException
            try {
                if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED) {
                    Log.d("StepCounter", "注册步数传感器监听器")
                    val success = sensorManager?.registerListener(
                        stepSensorListener,
                        stepSensor,
                        SensorManager.SENSOR_DELAY_NORMAL
                    ) ?: false
                    
                    if (success) {
                        isMonitoring = true
                        userStartedMonitoring = true  // 标记用户已启动监测
                        Log.i("StepCounter", "✅ 步数监测已成功启动，等待传感器数据...")
                        Toast.makeText(this, "步数监测已启动", Toast.LENGTH_SHORT).show()
                    } else {
                        Log.e("StepCounter", "❌ 传感器监听器注册失败")
                        Toast.makeText(this, "传感器注册失败", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.w("StepCounter", "权限未授予，无法启动步数监测")
                    Toast.makeText(this, "需要活动识别权限才能监测步数", Toast.LENGTH_LONG).show()
                }
            } catch (e: SecurityException) {
                Log.e("StepCounter", "权限异常，无法启动步数监测: ${e.message}")
                Toast.makeText(this, "权限异常，无法监测步数", Toast.LENGTH_LONG).show()
            }
        } else {
            Log.w("StepCounter", "无法启动监测: stepSensor=$stepSensor, sensorManager=$sensorManager")
            Toast.makeText(this, "设备不支持步数传感器", Toast.LENGTH_LONG).show()
        }
    }
    
    private fun stopStepMonitoring() {
        Log.d("StepCounter", "临时停止步数监测（应用进入后台），注销传感器监听器")
        sensorManager?.unregisterListener(stepSensorListener)
        isMonitoring = false
        Log.d("StepCounter", "传感器监听器已注销，当前步数: $stepCount")
    }
    
    private fun showLotteryReminder() {
        Log.i("StepCounter", "发送抽奖提醒通知，当前步数: $stepCount")
        
        // 检查通知权限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {
                Log.w("StepCounter", "没有通知权限，无法发送通知")
                return
            }
        }
        
        val notificationId = 1
        val notification = NotificationCompat.Builder(this, "step_counter_channel")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("步数目标达成！")
            .setContentText("恭喜！您已走完6666步，快来抽奖吧！")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        try {
            with(NotificationManagerCompat.from(this)) {
                notify(notificationId, notification)
                Log.i("StepCounter", "✅ 通知已成功发送到通知栏，通知ID: $notificationId")
            }
        } catch (e: SecurityException) {
            Log.e("StepCounter", "发送通知失败: ${e.message}")
        }
    }
    
    override fun onPause() {
        Log.d("StepCounter", "应用进入后台，检查是否需要停止监测")
        super.onPause()
        if (isMonitoring) {
            Log.d("StepCounter", "应用暂停，临时停止步数监测（保留userStartedMonitoring标志）")
            stopStepMonitoring()
        }
    }
    
    override fun onResume() {
        Log.d("StepCounter", "应用回到前台，检查是否需要恢复监测")
        super.onResume()
        // 使用 userStartedMonitoring 标志判断是否需要恢复监测
        if (userStartedMonitoring && !isMonitoring) {
            Log.d("StepCounter", "应用恢复，重新开始步数监测")
            startStepMonitoring()
        }
    }
}

@Composable
fun StepCounterApp(
    stepCount: Int,
    isMonitoring: Boolean,
    onStartMonitoring: () -> Unit
) {
    // 定义渐变背景色
    val gradientColors = listOf(
        Color(0xFF667eea), // 紫蓝色
        Color(0xFF764ba2), // 深紫色
        Color(0xFFf093fb), // 粉紫色
        Color(0xFF4facfe)  // 天蓝色
    )
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = gradientColors
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 标题卡片
            Card(
                modifier = Modifier
                    .padding(bottom = 32.dp)
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.95f)
                )
            ) {
                Text(
                    text = "🚶 步数监测器",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF667eea),
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)
                )
            }
            
            // 步数显示卡片
            Card(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .shadow(12.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "当前步数",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Text(
                        text = "$stepCount",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 64.sp,
                        color = Color(0xFF667eea)
                    )
                    
                    Text(
                        text = "步",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            
            // 目标提示卡片
            if (stepCount >= 6666) {
                Card(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFD700).copy(alpha = 0.95f)
                    )
                ) {
                    Text(
                        text = "🎉 恭喜！已达到6666步\n快来抽奖吧！",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(24.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎯 目标：6666步",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFF764ba2),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "还需 ${6666 - stepCount} 步",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    }
                }
            }
            
            // 按钮或状态显示
            if (!isMonitoring) {
                Button(
                    onClick = onStartMonitoring,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .shadow(8.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF667eea)
                    )
                ) {
                    Text(
                        text = "🚀 开始监测步数",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            } else {
                Card(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50).copy(alpha = 0.95f)
                    )
                ) {
                    Text(
                        text = "✅ 正在监测步数",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StepCounterPreview() {
    MyApplicationTheme {
        StepCounterApp(
            stepCount = 1234,
            isMonitoring = false,
            onStartMonitoring = {}
        )
    }
}