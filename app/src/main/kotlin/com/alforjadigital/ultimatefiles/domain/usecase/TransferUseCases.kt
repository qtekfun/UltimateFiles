package com.alforjadigital.ultimatefiles.domain.usecase

import com.alforjadigital.ultimatefiles.core.model.FileItem
import com.alforjadigital.ultimatefiles.core.model.OperationType
import com.alforjadigital.ultimatefiles.core.model.TransferRequest
import com.alforjadigital.ultimatefiles.domain.history.TransferHistoryRecorder
import com.alforjadigital.ultimatefiles.domain.repository.FileSystemRepository
import com.alforjadigital.ultimatefiles.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import com.alforjadigital.ultimatefiles.domain.transfer.TransferCoordinator

/** Queues a background copy of [items] into [targetDirectory]. */
class BatchCopyUseCase(
    private val coordinator: TransferCoordinator,
    private val preferences: UserPreferencesRepository,
) {
    suspend operator fun invoke(items: List<FileItem>, targetDirectory: String) {
        val verify = preferences.preferences.first().verifyCopies
        coordinator.enqueue(TransferRequest(OperationType.COPY, items, targetDirectory, verify))
    }
}

/** Queues a background move (copy + delete source) of [items] into [targetDirectory]. */
class BatchMoveUseCase(
    private val coordinator: TransferCoordinator,
    private val preferences: UserPreferencesRepository,
) {
    suspend operator fun invoke(items: List<FileItem>, targetDirectory: String) {
        val verify = preferences.preferences.first().verifyCopies
        coordinator.enqueue(TransferRequest(OperationType.CUT, items, targetDirectory, verify))
    }
}

class DeleteUseCase(
    private val repository: FileSystemRepository,
    private val recorder: TransferHistoryRecorder,
) {
    suspend operator fun invoke(items: List<FileItem>): Result<Unit> =
        repository.delete(items).also { recorder.recordDelete(items, it) }
}
