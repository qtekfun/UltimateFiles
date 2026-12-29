package com.alforjadigital.ultimatefiles.di

import com.alforjadigital.ultimatefiles.data.system.labelRes
import com.alforjadigital.ultimatefiles.data.repository.MediaStoreCategorySource
import com.alforjadigital.ultimatefiles.data.repository.CategoryFileSystemRepository
import android.os.Environment
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.alforjadigital.ultimatefiles.R
import com.alforjadigital.ultimatefiles.core.datastore.DataStoreUserPreferencesRepository
import com.alforjadigital.ultimatefiles.core.model.PanelId
import com.alforjadigital.ultimatefiles.data.backup.BackupFiles
import com.alforjadigital.ultimatefiles.data.backup.BackupManager
import com.alforjadigital.ultimatefiles.data.io.FileStreamCopier
import com.alforjadigital.ultimatefiles.data.network.ConnectionProblems
import com.alforjadigital.ultimatefiles.data.network.FileUploadResumeStore
import com.alforjadigital.ultimatefiles.data.network.SftpAccountService
import com.alforjadigital.ultimatefiles.data.network.SmbAccountService
import com.alforjadigital.ultimatefiles.data.network.SmbConnector
import com.alforjadigital.ultimatefiles.data.network.SshConnector
import com.alforjadigital.ultimatefiles.data.network.UploadResumeStore
import com.alforjadigital.ultimatefiles.data.network.WebDavAccountService
import com.alforjadigital.ultimatefiles.data.network.WebDavClient
import com.alforjadigital.ultimatefiles.data.repository.ArchiveFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.DataStoreAccountRepository
import com.alforjadigital.ultimatefiles.data.repository.FileDraftStore
import com.alforjadigital.ultimatefiles.data.repository.FileReadingPositionStore
import com.alforjadigital.ultimatefiles.data.repository.FileTransferHistoryRepository
import com.alforjadigital.ultimatefiles.data.repository.FileTransferJournal
import com.alforjadigital.ultimatefiles.data.repository.LocalFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.RoutingFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.SafFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.SftpFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.SmbFileSystemRepository
import com.alforjadigital.ultimatefiles.data.repository.WebDavFileSystemRepository
import com.alforjadigital.ultimatefiles.data.service.ServiceTransferLauncher
import com.alforjadigital.ultimatefiles.data.service.TransferNotifications
import com.alforjadigital.ultimatefiles.data.system.AndroidKeystoreCipher
import com.alforjadigital.ultimatefiles.data.system.CompositeVolumeChangeSource
import com.alforjadigital.ultimatefiles.data.system.IncomingFiles
import com.alforjadigital.ultimatefiles.data.system.IntentFactory
import com.alforjadigital.ultimatefiles.data.system.RemovableStorage
import com.alforjadigital.ultimatefiles.data.system.SystemVolumeMonitor
import com.alforjadigital.ultimatefiles.data.thumbnail.ThumbnailLoader
import com.alforjadigital.ultimatefiles.domain.clipboard.ClipboardManager
import com.alforjadigital.ultimatefiles.domain.connection.ConnectionFailureClassifier
import com.alforjadigital.ultimatefiles.domain.connection.ConnectionHealth
import com.alforjadigital.ultimatefiles.domain.history.TransferHistoryRecorder
import com.alforjadigital.ultimatefiles.domain.history.TransferHistoryRepository
import com.alforjadigital.ultimatefiles.domain.repository.AccountRepository
import com.alforjadigital.ultimatefiles.domain.repository.DraftStore
import com.alforjadigital.ultimatefiles.domain.repository.FileSystemRepository
import com.alforjadigital.ultimatefiles.domain.repository.ReadingPositionStore
import com.alforjadigital.ultimatefiles.domain.repository.SecretCipher
import com.alforjadigital.ultimatefiles.domain.repository.UserPreferencesRepository
import com.alforjadigital.ultimatefiles.domain.repository.VolumeChangeSource
import com.alforjadigital.ultimatefiles.domain.transfer.TransferCoordinator
import com.alforjadigital.ultimatefiles.domain.transfer.TransferJournal
import com.alforjadigital.ultimatefiles.domain.transfer.TransferServiceLauncher
import com.alforjadigital.ultimatefiles.domain.usecase.BatchCopyUseCase
import com.alforjadigital.ultimatefiles.domain.usecase.BatchMoveUseCase
import com.alforjadigital.ultimatefiles.domain.usecase.BuildBreadcrumbUseCase
import com.alforjadigital.ultimatefiles.domain.usecase.DeleteUseCase
import com.alforjadigital.ultimatefiles.domain.usecase.HashCalcUseCase
import com.alforjadigital.ultimatefiles.domain.usecase.SizeAnalyzer
import com.alforjadigital.ultimatefiles.domain.usecase.StreamCopier
import com.alforjadigital.ultimatefiles.domain.usecase.TransferEngine
import com.alforjadigital.ultimatefiles.ui.analysis.SizeAnalysisViewModel
import com.alforjadigital.ultimatefiles.ui.browser.BrowserViewModel
import com.alforjadigital.ultimatefiles.ui.dualpanel.DragDropState
import com.alforjadigital.ultimatefiles.ui.history.HistoryViewModel
import com.alforjadigital.ultimatefiles.ui.main.MainViewModel
import com.alforjadigital.ultimatefiles.ui.settings.SettingsViewModel
import java.io.File
import kotlinx.coroutines.flow.first
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
    single { ClipboardManager() }
    single<ReadingPositionStore> { FileReadingPositionStore(File(androidContext().filesDir, "reading-positions.tsv")) }
    single<DraftStore> { FileDraftStore(File(androidContext().filesDir, "editor-drafts")) }

    single<StreamCopier> { FileStreamCopier() }
    single { RemovableStorage(androidContext()) }
    single {
        val removable = get<RemovableStorage>()
        @Suppress("DEPRECATION")
        LocalFileSystemRepository(
            root = Environment.getExternalStorageDirectory(),
            label = androidContext().getString(R.string.storage_internal),
            extraVolumes = removable::volumes,
        )
    }
    single { SafFileSystemRepository(androidContext()) }
    single<SecretCipher> { AndroidKeystoreCipher() }
    single<AccountRepository> { DataStoreAccountRepository(get(), get()) }
    single { WebDavClient() }
    single<UploadResumeStore> { FileUploadResumeStore(File(androidContext().filesDir, "upload-resume.tsv")) }
    single { WebDavFileSystemRepository(accounts = get(), client = get(), resumeStore = get()) }
    single {
        val scope = this
        WebDavAccountService(accounts = get(), client = get(), onAccountChanged = { scope.get<WebDavFileSystemRepository>().forget(it) })
    }
    single { SshConnector() }
    single { IncomingFiles(androidContext(), get()) }
    single { SftpFileSystemRepository(accounts = get(), connector = get()) }
    single {
        val scope = this
        SftpAccountService(accounts = get(), connector = get(), onAccountChanged = { scope.get<SftpFileSystemRepository>().forget(it) })
    }
    single { SmbConnector() }
    single { SmbFileSystemRepository(accounts = get(), connector = get()) }
    single {
        val scope = this
        SmbAccountService(accounts = get(), connector = get(), onAccountChanged = { scope.get<SmbFileSystemRepository>().forget(it) })
    }
    single {
        val scope = this
        ArchiveFileSystemRepository(source = { scope.get<FileSystemRepository>() }, cacheDir = File(androidContext().cacheDir, "archives"))
    }
    single {
        val context = androidContext()
        CategoryFileSystemRepository(
            source = MediaStoreCategorySource(context.contentResolver),
            label = { context.getString(it.labelRes()) },
        )
    }
    single<FileSystemRepository> {
        RoutingFileSystemRepository(
            local = get<LocalFileSystemRepository>(),
            saf = get<SafFileSystemRepository>(),
            webDav = get<WebDavFileSystemRepository>(),
            sftp = get<SftpFileSystemRepository>(),
            archive = get<ArchiveFileSystemRepository>(),
            smb = get<SmbFileSystemRepository>(),
            categories = get<CategoryFileSystemRepository>(),
        )
    }

    single { ConnectionHealth() }
    single<ConnectionFailureClassifier> { ConnectionProblems }
    single { TransferEngine(repository = get(), copier = get(), classifier = get()) }
    single<TransferServiceLauncher> { ServiceTransferLauncher(androidContext()) }
    single<TransferHistoryRepository> { FileTransferHistoryRepository(File(androidContext().filesDir, "history.tsv")) }
    single {
        val accounts = get<AccountRepository>()
        TransferHistoryRecorder(
            history = get(),
            files = get(),
            accountLabelOf = { id -> accounts.accounts.first().firstOrNull { it.id == id }?.label },
        )
    }
    single<VolumeChangeSource> { CompositeVolumeChangeSource(SystemVolumeMonitor(androidContext()), get()) }
    single<TransferJournal> { FileTransferJournal(File(androidContext().filesDir, "transfer-journal.json")) }
    single { TransferCoordinator(engine = get(), recorder = get(), journal = get(), launcher = get(), health = get()) }
    single { TransferNotifications(androidContext()) }

    factory { BatchCopyUseCase(get(), get()) }
    factory { BatchMoveUseCase(get(), get()) }
    factory { DeleteUseCase(get(), get()) }
    factory { BuildBreadcrumbUseCase(get()) }
    factory { HashCalcUseCase(get()) }

    single<DataStore<Preferences>> {
        PreferenceDataStoreFactory.create { androidContext().preferencesDataStoreFile("settings") }
    }
    single<UserPreferencesRepository> { DataStoreUserPreferencesRepository(get()) }
    single { IntentFactory(androidContext()) }
    single { ThumbnailLoader(androidContext(), get(), get()) }
    single { DragDropState() }

    // ViewModels are created through ViewModelProvider factories in the UI; Koin only supplies the dependencies.
    factory { MainViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    single { BackupManager(preferences = get(), accounts = get()) }
    single { BackupFiles(androidContext()) }
    factory { SettingsViewModel(get(), get(), get()) }
    factory { HistoryViewModel(get(), get()) }
    factory { SizeAnalyzer(get()) }
    factory { SizeAnalysisViewModel(get()) }
    factory { params ->
        val accounts = get<AccountRepository>()
        BrowserViewModel(
            panel = params.get<PanelId>(),
            repository = get(),
            preferences = get(),
            clipboardManager = get(),
            coordinator = get(),
            buildBreadcrumb = get(),
            deleteFiles = get(),
            calculateHash = get(),
            copyFiles = get(),
            moveFiles = get(),
            dragDrop = get(),
            volumeChanges = get(),
            classifier = get(),
            health = get(),
            accountLabelOf = { id -> accounts.accounts.first().firstOrNull { it.id == id }?.label },
        )
    }
}
