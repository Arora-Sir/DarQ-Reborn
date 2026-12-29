package com.kieronquinn.app.darq

import android.Manifest
import android.app.Application
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.util.Log
import com.kieronquinn.app.darq.service.background.DarqPersistentService
import com.kieronquinn.app.darq.components.github.UpdateChecker
import com.kieronquinn.app.darq.components.navigation.Navigation
import com.kieronquinn.app.darq.components.navigation.NavigationImpl
import com.kieronquinn.app.darq.components.settings.AppSharedPreferences
import com.kieronquinn.app.darq.components.settings.DarqSharedPreferences
import com.kieronquinn.app.darq.components.xposed.XposedBridge
import com.kieronquinn.app.darq.model.settings.IPCSetting
import com.kieronquinn.app.darq.providers.DarqServiceConnectionProvider
import com.kieronquinn.app.darq.providers.blur.BlurProvider
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.BackupRestoreBottomSheetViewModel
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.BackupRestoreBottomSheetViewModelImpl
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.backup.BackupRestoreBackupBottomSheetViewModel
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.backup.BackupRestoreBackupBottomSheetViewModelImpl
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.restore.BackupRestoreRestoreBottomSheetViewModelImpl
import com.kieronquinn.app.darq.ui.screens.bottomsheets.backuprestore.restore.BackupRestoreRestoreViewModel
import com.kieronquinn.app.darq.ui.screens.bottomsheets.update.UpdateDownloadBottomSheetViewModel
import com.kieronquinn.app.darq.ui.screens.bottomsheets.update.UpdateDownloadBottomSheetViewModelImpl
import com.kieronquinn.app.darq.ui.screens.container.ContainerSharedViewModel
import com.kieronquinn.app.darq.ui.screens.container.ContainerSharedViewModelImpl
import com.kieronquinn.app.darq.ui.screens.dialogs.LocationPermissionDialogViewModel
import com.kieronquinn.app.darq.ui.screens.dialogs.LocationPermissionDialogViewModelImpl
import com.kieronquinn.app.darq.ui.screens.settings.SettingsViewModel
import com.kieronquinn.app.darq.ui.screens.settings.SettingsViewModelImpl
import com.kieronquinn.app.darq.ui.screens.settings.apppicker.SettingsAppPickerViewModel
import com.kieronquinn.app.darq.ui.screens.settings.apppicker.SettingsAppPickerViewModelImpl
import com.kieronquinn.app.darq.ui.screens.settings.developer.SettingsDeveloperOptionsViewModel
import com.kieronquinn.app.darq.ui.screens.settings.developer.SettingsDeveloperOptionsViewModelImpl
import com.kieronquinn.app.darq.utils.AppIconRequestHandler
import com.kieronquinn.app.darq.components.theme.ThemeManager
import com.kieronquinn.app.darq.components.diagnostics.CrashReporter
import com.kieronquinn.app.darq.components.diagnostics.DiagnosticsHeader
import com.kieronquinn.app.darq.components.apps.InstalledAppsRepository
import com.squareup.picasso.Picasso
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.sui.Sui
import com.kieronquinn.app.darq.utils.extensions.isShizukuInstalled
import com.kieronquinn.app.darq.utils.hasRootShell
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider
import android.content.pm.PackageManager
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import androidx.core.content.ContextCompat

class DarqApplication : Application() {

    private val serviceModule = module {
        single { DarqServiceConnectionProvider(get(), get()) }
    }

    private val appComponentsModule = module {
        single<DarqSharedPreferences> { AppSharedPreferences(get()) }
        single<Navigation> { NavigationImpl() }
        single { UpdateChecker(get()) }
        single { DiagnosticsHeader(get(), get()) }
        single { InstalledAppsRepository(get()) }
    }

    private val viewModelsModule = module {
        viewModel<ContainerSharedViewModel>{ ContainerSharedViewModelImpl(get(), get(), get(), get()) }
        viewModel<SettingsViewModel>{ SettingsViewModelImpl(get(), get(), get()) }
        viewModel<SettingsAppPickerViewModel>{ SettingsAppPickerViewModelImpl(get(), get()) }
        viewModel<SettingsDeveloperOptionsViewModel>{ SettingsDeveloperOptionsViewModelImpl(get()) }
        viewModel<UpdateDownloadBottomSheetViewModel>{ UpdateDownloadBottomSheetViewModelImpl() }
        viewModel<LocationPermissionDialogViewModel> { LocationPermissionDialogViewModelImpl(get(), get()) }
        viewModel<BackupRestoreBottomSheetViewModel> { BackupRestoreBottomSheetViewModelImpl(get()) }
        viewModel<BackupRestoreBackupBottomSheetViewModel> { BackupRestoreBackupBottomSheetViewModelImpl(get(), get(), get()) }
        viewModel<BackupRestoreRestoreViewModel> { BackupRestoreRestoreBottomSheetViewModelImpl(get(), get(), get()) }
    }

    private val providersModule = module {
        single { BlurProvider.getBlurProvider(resources) }
    }

    override fun attachBaseContext(base: Context) {
        //Strings read through the application context follow the chosen language from the first moment of the process
        super.attachBaseContext(com.kieronquinn.app.darq.components.theme.AppLanguage.wrap(base))
        //LSPosed 2.x and Vector deliver their service binder through a content provider, so the listener is registered before any provider runs
        XposedBridge.register()
    }

    override fun onCreate() {
        super.onCreate()
        //First, so a crash anywhere in startup still leaves a report
        CrashReporter.install(this)
        runCatching {
            //Allows blurs on some devices, doesn't really matter if it fails
            HiddenApiBypass.addHiddenApiExemptions("L")
        }
        Picasso.setSingletonInstance(
            Picasso.Builder(this)
                .addRequestHandler(AppIconRequestHandler(this))
                .build()
        )
        startKoin {
            androidContext(this@DarqApplication)
            modules(serviceModule, appComponentsModule, viewModelsModule, providersModule)
        }
        val applicationThread = Context::class.java.getMethod("getIApplicationThread").invoke(this as Context)
        Log.d("DarQA", "ApplicationThread $applicationThread")
        Sui.init(packageName)
        ShizukuProvider.enableMultiProcessSupport(true)
        restoreSettingsSnapshot()
        ThemeManager.applyNightMode(get())
        get<InstalledAppsRepository>().refresh()
        
        val settings = get<DarqSharedPreferences>()
        if (settings.persistentService) {
            try {
                startForegroundService(Intent(this, DarqPersistentService::class.java))
            } catch (e: Exception) {
                Log.e("DarQA", "Failed to start persistent service from Application context (likely background execution)", e)
                CrashReporter.recordHandled(this, "Persistent service start", e)
            }
        }

        val connectionProvider = get<DarqServiceConnectionProvider>()
        XposedBridge.attach(settings.sharedPreferences) { active ->
            notifyXposedActive(connectionProvider, active)
        }
        if (!hasRootShell() && isShizukuInstalled()) {
                val binderReceivedListener = object : Shizuku.OnBinderReceivedListener {
                override fun onBinderReceived() {
                    Log.i("DarQA", "Shizuku binder received")
                    GlobalScope.launch(Dispatchers.IO) {
                        val selfPermission = Shizuku.checkSelfPermission()
                        kotlinx.coroutines.withContext(Dispatchers.Main) {
                            try {
                                if (selfPermission == PackageManager.PERMISSION_GRANTED) {
                                    connectionProvider.getService()
                                }
                            } catch (e: Throwable) {
                                Log.e("DarQA", "Failed to auto-bind to Shizuku service", e)
                            }
                        }
                    }
                }
            }
            Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)

            GlobalScope.launch(Dispatchers.IO) {
                try {
                    if (Shizuku.pingBinder()) {
                        val selfPermission = Shizuku.checkSelfPermission()
                        if (selfPermission == PackageManager.PERMISSION_GRANTED) {
                            Log.i("DarQA", "Shizuku binder already active on Application startup. Binding service...")
                            kotlinx.coroutines.withContext(Dispatchers.Main) {
                                try {
                                    connectionProvider.getService()
                                } catch (e: Exception) {
                                    Log.e("DarQA", "Failed to auto-bind to Shizuku service", e)
                                }
                            }
                        }
                    }
                } catch (e: Throwable) {
                    Log.e("DarQA", "Failed to check Shizuku status on startup", e)
                }
            }
        }
    }

    //Runs before anything reads settings, so a snapshot restored after an LSPosed preferences redirect change is what every component sees
    private fun restoreSettingsSnapshot(){
        val settings = get<DarqSharedPreferences>() as? AppSharedPreferences ?: return
        val hasLocationPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        try {
            runBlocking { settings.restoreSnapshotIfNewer(hasLocationPermission) }
        } catch (e: Exception) {
            Log.e("DarQA", "Failed to restore settings snapshot", e)
        }
    }

    //A privileged service that bound before the framework service did must learn the new state, so it stops or resumes managing the global force dark property
    private fun notifyXposedActive(connectionProvider: DarqServiceConnectionProvider, active: Boolean) {
        val service = connectionProvider.getConnectedServiceOrNull() ?: return
        GlobalScope.launch(Dispatchers.IO) {
            try {
                service.notifySettingsChange(IPCSetting(isXposedActive = active))
            } catch (e: Exception) {
                Log.w("DarQA", "Failed to notify service of Xposed state", e)
            }
        }
    }

    override fun registerReceiver(receiver: BroadcastReceiver?, filter: IntentFilter?): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.registerReceiver(receiver, filter, RECEIVER_EXPORTED)
        } else {
            super.registerReceiver(receiver, filter)
        }
    }

    override fun registerReceiver(
        receiver: BroadcastReceiver?,
        filter: IntentFilter?,
        flags: Int
    ): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val updatedFlags = if ((flags and RECEIVER_EXPORTED == 0) && (flags and RECEIVER_NOT_EXPORTED == 0)) {
                flags or RECEIVER_EXPORTED
            } else {
                flags
            }
            super.registerReceiver(receiver, filter, updatedFlags)
        } else {
            super.registerReceiver(receiver, filter, flags)
        }
    }

    override fun registerReceiver(
        receiver: BroadcastReceiver?,
        filter: IntentFilter?,
        broadcastPermission: String?,
        scheduler: Handler?
    ): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.registerReceiver(receiver, filter, broadcastPermission, scheduler, RECEIVER_EXPORTED)
        } else {
            super.registerReceiver(receiver, filter, broadcastPermission, scheduler)
        }
    }

    override fun registerReceiver(
        receiver: BroadcastReceiver?,
        filter: IntentFilter?,
        broadcastPermission: String?,
        scheduler: Handler?,
        flags: Int
    ): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val updatedFlags = if ((flags and RECEIVER_EXPORTED == 0) && (flags and RECEIVER_NOT_EXPORTED == 0)) {
                flags or RECEIVER_EXPORTED
            } else {
                flags
            }
            super.registerReceiver(receiver, filter, broadcastPermission, scheduler, updatedFlags)
        } else {
            super.registerReceiver(receiver, filter, broadcastPermission, scheduler, flags)
        }
    }

}