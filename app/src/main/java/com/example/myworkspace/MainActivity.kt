package com.example.myworkspace

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnCreateWork = findViewById<Button>(R.id.btnCreateWork)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, MyAdminReceiver::class.java)

        btnCreateWork.setOnClickListener {
            if (dpm.isProfileOwnerApp(packageName)) {
                Toast.makeText(this, "已經成功建立咗公司空間！", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            try {
                val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).apply {
                    putExtra(
                        DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
                        adminComponent
                    )
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "無法建立：${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
