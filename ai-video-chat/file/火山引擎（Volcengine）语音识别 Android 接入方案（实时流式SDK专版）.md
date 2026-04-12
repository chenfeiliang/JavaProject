# 火山引擎（Volcengine）语音识别 Android 接入方案（实时流式SDK专版）

## 2.3 实时流式SDK混淆配置（ProGuard）

避免混淆SDK核心类，确保实时流式识别正常运行，在 `proguard-rules.pro` 添加：

```proguard
-keep class com.volcengine.asr.** { *; } <!-- 实时流式SDK核心类 -->
-keep class com.volcengine.mars.** { *; } <!-- SDK依赖类 -->
-keepattributes Signature
-keepattributes *Annotation*
```

# 三、实时流式识别核心实现流程

## 3.1 实时流式SDK初始化

建议在 `Application` 或启动页初始化，确保实时识别启动速度，适配流式传输需求：

```java
import com.volcengine.asr.AsrClient;
import com.volcengine.asr.AsrConfig;

public class MyApplication extends Application {
    // 替换为你的火山引擎密钥（实时流式识别必需）
    private static final String AK = "你的AccessKey";
    private static final String SK = "你的SecretKey";
    private static final String APP_ID = "你的AppID";

    @Override
    public void onCreate() {
        super.onCreate();
        // 初始化实时流式语音识别SDK
        initRealTimeAsrSdk();
    }

    private void initRealTimeAsrSdk() {
        AsrConfig config = new AsrConfig();
        // 密钥配置（必填）
        config.setAccessKey(AK);
        config.setSecretKey(SK);
        config.setAppId(APP_ID);
        
        // 实时流式识别推荐配置（优化实时性和准确率）
        config.setEnablePunctuation(true); // 自动加标点，无需后续处理
        config.setSampleRate(16000); // 16kHz 采样率（实时流式识别标准，最优）
        config.setLanguage("zh-CN"); // 中文识别（支持多语言，按需配置）
        config.setEnableVad(true); // 开启 VAD（静音检测），避免无效语音上传
        config.setSilenceTime(1000); // 尾静音 1000ms 断句，适配实时对话场景
        
        // 初始化SDK，传入上下文（实时流式识别需全局初始化）
        AsrClient.getInstance().init(getApplicationContext(), config);
    }
}
```

## 3.2 动态申请录音权限（实时流式识别必需）

实时流式识别需采集本地语音，需动态申请录音权限（Android 6.0+ 必需）：

```java
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class AsrRealTimeActivity extends AppCompatActivity {
    // 录音权限请求码
    private static final int PERMISSION_RECORD_AUDIO = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asr_real_time);
        // 启动时检查录音权限
        checkAndRequestRecordPermission();
    }

    // 检查并申请录音权限（实时流式识别必需）
    private void checkAndRequestRecordPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            // 未授权，申请权限
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSION_RECORD_AUDIO);
        } else {
            // 已授权，可初始化实时识别
        }
    }

    // 权限申请回调
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 权限通过，可启动实时流式识别
            } else {
                Toast.makeText(this, "请开启录音权限，否则无法使用实时语音识别", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
```

## 3.3 实时流式识别核心逻辑（录音+实时转写）

### 3.3.1 创建实时识别监听器（接收流式结果）

实时流式识别会增量返回识别结果，通过监听器接收临时结果、最终结果和错误信息：

```java
import com.volcengine.asr.AsrListener;
import com.volcengine.asr.model.AsrError;
import com.volcengine.asr.model.AsrResult;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

// 初始化实时识别监听器
private AsrListener createRealTimeAsrListener(TextView tvResult) {
    // 主线程Handler，用于更新UI（识别结果需在主线程展示）
    Handler mainHandler = new Handler(Looper.getMainLooper());
    return new AsrListener() {
        // 临时识别结果（流式增量返回，实时更新）
        @Override
        public void onPartialResult(AsrResult result) {
            if (result != null && result.getText() != null) {
                mainHandler.post(() -> {
                    tvResult.setText("实时识别中：" + result.getText());
                });
            }
        }

        // 最终识别结果（一句话结束，静音检测触发）
        @Override
        public void onFinalResult(AsrResult result) {
            if (result != null && result.getText() != null) {
                mainHandler.post(() -> {
                    tvResult.setText("最终识别结果：" + result.getText());
                });
            }
        }

        // 识别出错（实时流式传输异常、权限问题等）
        @Override
        public void onError(AsrError error) {
            mainHandler.post(() -> {
                Toast.makeText(AsrRealTimeActivity.this,
                        "实时识别错误：" + error.getCode() + "，" + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            });
        }

        // 音量回调（0-100，可用于UI音量动画，优化实时体验）
        @Override
        public void onVolumeChanged(int volume) {
            // 可选：更新UI音量进度条
        }

        // 开始录音（实时流式识别启动成功）
        @Override
        public void onStartRecord() {
            mainHandler.post(() -> {
                //  更新UI，提示"正在录音识别"
            });
        }

        // 结束录音（实时流式识别停止）
        @Override
        public void onStopRecord() {
            mainHandler.post(() -> {
                // 更新UI，提示"识别结束"
            });
        }
    };
}
```

### 3.3.2 启动/停止实时流式识别

绑定监听器后，通过按钮控制实时识别的启动与停止，实现录音+实时转写：

```java
import com.volcengine.asr.AsrClient;
import android.widget.Button;
import android.widget.TextView;

public class AsrRealTimeActivity extends AppCompatActivity {
    private Button btnStart;
    private TextView tvResult;
    private AsrListener asrListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asr_real_time);
        btnStart = findViewById(R.id.btn_start_asr);
        tvResult = findViewById(R.id.tv_asr_result);
        
        // 初始化监听器
        asrListener = createRealTimeAsrListener(tvResult);
        // 绑定监听器到实时流式SDK
        AsrClient.getInstance().setAsrListener(asrListener);
        
        // 启动/停止实时识别按钮点击事件
        btnStart.setOnClickListener(v -> {
            if (!AsrClient.getInstance().isRecording()) {
                // 检查录音权限，无权限则申请
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    checkAndRequestRecordPermission();
                    return;
                }
                // 启动实时流式识别（开始录音+实时上传语音流）
                AsrClient.getInstance().startRecord();
            } else {
                // 停止实时流式识别（停止录音，返回最终结果）
                AsrClient.getInstance().stopRecord();
            }
        });
    }

    // 省略 checkAndRequestRecordPermission() 和 createRealTimeAsrListener() 方法（见3.2、3.3.1）
}
```

# 四、实时流式SDK常见问题与排查

- **实时识别无结果/卡顿**：检查AK/SK/AppID是否正确、网络是否稳定；确认录音权限已开启；检查音频采样率是否为16kHz（实时流式最优）。

- **录音失败**：确认录音权限已授权；检查设备麦克风是否正常；避免其他App占用麦克风。

- **实时结果不准确**：开启VAD静音检测，减少无效语音干扰；添加热词（优化专业词汇识别）；确保录音环境无明显噪音。

- **识别中断**：检查网络连接（实时流式依赖稳定网络）；避免App被后台杀死；开启WAKE_LOCK权限。
> （注：文档部分内容可能由 AI 生成）