package com.example.myworkspace

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.UserManager
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val REQ_PROVISION = 1001

    private lateinit var tvBadge: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvDesc: TextView
    private lateinit var btnPrimary: Button
    private lateinit var tvGuideTitle: TextView
    private lateinit var tvGuideBody: TextView
    private lateinit var btnSecondary: Button
    private lateinit var tvFooter: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvBadge = findViewById(R.id.tvBadge)
        tvTitle = findViewById(R.id.tvTitle)
        tvDesc = findViewById(R.id.tvDesc)
        btnPrimary = findViewById(R.id.btnPrimary)
        tvGuideTitle = findViewById(R.id.tvGuideTitle)
        tvGuideBody = findViewById(R.id.tvGuideBody)
        btnSecondary = findViewById(R.id.btnSecondary)
        tvFooter = findViewById(R.id.tvFooter)

        refreshUI()
    }

    override fun onResume() {
        super.onResume()
        refreshUI()
    }

    private fun refreshUI() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val um = getSystemService(Context.USER_SERVICE) as UserManager
        val adminComponent = ComponentName(this, MyAdminReceiver::class.java)

        val isOwner = dpm.isProfileOwnerApp(packageName)
        val hasWorkProfile = um.userProfiles.size > 1
        val supported = packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)

        tvFooter.text = "MyWorkSpace v4.0 • Android ${Build.VERSION.RELEASE} • 零廣告・純離線"

        when {
            // 情況 1：目前喺「工作」分頁入面打開
            isOwner -> {
                tvBadge.text = "公司空間端"
                tvBadge.setBackgroundResource(R.drawable.bg_badge_ok)
                tvBadge.setTextColor(Color.parseColor("#166534"))
                tvTitle.text = "你目前位於「公司空間」"
                tvDesc.text = "呢度安裝嘅所有 App、聯絡人同相簿，都會同你出面嘅私人空間完全分開。"

                btnPrimary.visibility = View.VISIBLE
                btnPrimary.text = "打開 Play 商店下載公司 App"
                btnPrimary.setOnClickListener {
                    val playIntent = packageManager.getLaunchIntentForPackage("com.android.vending")
                    if (playIntent != null) {
                        startActivity(playIntent)
                    } else {
                        Toast.makeText(this, "找不到 Play 商店，請直接從工作分頁開啟", Toast.LENGTH_LONG).show()
                    }
                }

                tvGuideTitle.text = "實用小貼士"
                tvGuideBody.text =
                    "1. 喺 Play 商店登入公司 Google 帳號，就可以裝第二份任何公司 App。\n\n" +
                    "2. 放工想靜音：由螢幕最頂拉落嚟，撳一下「工作應用程式」開關，所有公司 App 即刻暫停通知。\n\n" +
                    "3. 返工再撳一下同一個開關，所有通知即刻恢復。"
                btnSecondary.visibility = View.GONE
            }

            // 情況 2：私人空間打開，而且「公司空間」已經建好咗
            hasWorkProfile -> {
                tvBadge.text = "已建立完成"
                tvBadge.setBackgroundResource(R.drawable.bg_badge_ok)
                tvBadge.setTextColor(Color.parseColor("#166534"))
                tvTitle.text = "公司空間已就緒"
                tvDesc.text = "你部手機已經有兩個獨立空間（個人 / 工作），唔需要再重複建立。"

                // 收埋「建立」掣，避免誤撳彈出系統錯誤
                btnPrimary.visibility = View.GONE

                tvGuideTitle.text = "點樣打開同使用公司空間？"
                tvGuideBody.text =
                    "① 返回桌面，向上滑打開「應用程式清單」。\n\n" +
                    "② 點選上方分頁嘅「工作」（圖示右下角會有藍色公事包標記）。\n\n" +
                    "③ 打開工作分頁入面嘅「Play 商店」，登入公司帳號，下載第二份你想分開嘅 App。\n\n" +
                    "④ 放工一鍵靜音：拉下頂部快捷設定欄，撳「工作應用程式」即可暫停。"

                btnSecondary.visibility = View.VISIBLE
                btnSecondary.text = "前往系統帳戶設定（管理／日後移除）"
                btnSecondary.setOnClickListener {
                    try {
                        startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
                    } catch (e: Exception) {
                        startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }
            }

            // 情況 3：第一次打開，仲未建立
            else -> {
                tvBadge.text = if (supported) "準備就緒" else "裝置不支援"
                tvBadge.setBackgroundResource(R.drawable.bg_badge_info)
                tvBadge.setTextColor(Color.parseColor("#1D4ED8"))
                tvTitle.text = "建立你的第二個獨立空間"
                tvDesc.text =
                    "• 私人資料、相片與聊天紀錄完全唔受影響\n" +
                    "• 唔受手機內建雙開白名單限制\n" +
                    "• 全程大約需要 1–3 分鐘，完成後會多出「工作」分頁"

                btnPrimary.visibility = View.VISIBLE
                btnPrimary.isEnabled = supported
                btnPrimary.text = "一鍵建立公司空間"
                btnPrimary.setOnClickListener {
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
                        Toast.makeText(this, "無法建立：${e.message}", Toast.LENGTH_LONG).show()
                    }
                }

                tvGuideTitle.text = "建立完成後會點？"
                tvGuideBody.text =
                    "① 系統會顯示「正在下載…」，請唔好按返回掣，等佢自動完成。\n\n" +
                    "② 完成後返回呢個 App，畫面會自動更新做使用教學。\n\n" +
                    "③ 以後你只要喺應用程式清單切換「個人 / 工作」分頁就用得。"
                btnSecondary.visibility = View.GONE
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_PROVISION) {
            if (resultCode == Activity.RESULT_OK) {
                Toast.makeText(this, "建立完成！請切換到「工作」分頁使用", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "已取消建立，或系統拒絕請求", Toast.LENGTH_LONG).show()
            }
            refreshUI()
        }
    }
}