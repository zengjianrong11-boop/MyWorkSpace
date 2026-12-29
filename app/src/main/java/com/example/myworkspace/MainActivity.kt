package com.example.myworkspace

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.UserManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private val REQ_PROVISION = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        val btnCreateWork = findViewById<Button>(R.id.btnCreateWork)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val um = getSystemService(Context.USER_SERVICE) as UserManager
        val adminComponent = ComponentName(this, MyAdminReceiver::class.java)

        val hasManagedUsers = packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)
        val allowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)
        } else true
        val isOwner = dpm.isProfileOwnerApp(packageName)
        val profileCount = um.userProfiles.size

        tvStatus.text = buildString {
            appendLine("Android 版本: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("支援工作空間 (FEATURE_MANAGED_USERS): $hasManagedUsers")
            appendLine("系統允許建立 (isProvisioningAllowed): $allowed")
            appendLine("目前空間數量 (userProfiles): $profileCount")
            appendLine("本 App 已係管理員 (isProfileOwnerApp): $isOwner")
        }

        btnCreateWork.setOnClickListener {
            if (isOwner) {
                Toast.makeText(this, "已經成功建立咗公司空間！", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            try {
                val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
                    putExtra(
                        DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                        adminComponent
                    )
                    putExtra(
                        DevicePolicyManager.EXTRA_PROVISIONING_LEAVE_ALL_SYSTEM_APPS_ENABLED,
                        true
                    )
                }
                startActivityForResult(intent, REQ_PROVISION)
            } catch (e: Exception) {
                tvStatus.append("\n例外錯誤: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PROVISION) {
            val resName = when (resultCode) {
                Activity.RESULT_OK -> "RESULT_OK (成功)"
                Activity.RESULT_CANCELED -> "RESULT_CANCELED (被取消/拒絕)"
                else -> "代碼 $resultCode"
            }
            tvStatus.append("\n系統回傳結果: $resName")
        }
    }
}