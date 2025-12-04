package com.yourapp.core.features.list

import com.yourapp.core.models.Task
import com.yourapp.core.tca.Effect
import com.yourapp.core.tca.Reducer
import com.yourapp.core.tca.ReducerResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

/**
 * State for the List feature
 * Demonstrates loading states, error handling, and list management
 */
data class ListState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTaskId: String? = null
) {
    companion object {
        val initial = ListState()
    }
}

/**
 * Actions for the List feature
 * Demonstrates async operations and delegate patterns
 */
sealed interface ListAction {
    // User actions
    data object LoadTasks : ListAction
    data class TaskTapped(val taskId: String) : ListAction
    data class ToggleTaskCompletion(val taskId: String) : ListAction
    data class DeleteTask(val taskId: String) : ListAction
    data object AddNewTask : ListAction
    
    // Internal actions (from effects)
    data class TasksLoaded(val tasks: List<Task>) : ListAction
    data class LoadingFailed(val error: String) : ListAction
    data class TaskDeleted(val taskId: String) : ListAction
    
    // Delegate actions (to parent)
    sealed interface Delegate : ListAction {
        data class NavigateToTaskDetail(val taskId: String) : Delegate
        data object NavigateToAddTask : Delegate
    }
}

/**
 * Dependencies for the List feature
 */
interface ListDependencies {
    suspend fun fetchTasks(): Result<List<Task>>
    suspend fun toggleTaskCompletion(taskId: String): Result<Task>
    suspend fun deleteTask(taskId: String): Result<Unit>
}

/**
 * Reducer for the List feature
 */
class ListReducer(
    private val dependencies: ListDependencies
) : Reducer<ListState, ListAction> {
    
    override fun reduce(
        state: ListState,
        action: ListAction
    ): ReducerResult<ListState, ListAction> {
        return when (action) {
            ListAction.LoadTasks -> {
                ReducerResult.stateAndEffect(
                    state = state.copy(isLoading = true, error = null),
                    effect = loadTasksEffect()
                )
            }
            
            is ListAction.TasksLoaded -> {
                ReducerResult.state(
                    state.copy(
                        tasks = action.tasks,
                        isLoading = false,
                        error = null
                    )
                )
            }
            
            is ListAction.LoadingFailed -> {
                ReducerResult.state(
                    state.copy(
                        isLoading = false,
                        error = action.error
                    )
                )
            }
            
            is ListAction.TaskTapped -> {
                ReducerResult.stateAndEffect(
                    state = state.copy(selectedTaskId = action.taskId),
                    effect = navigateToDetailEffect(action.taskId)
                )
            }
            
            is ListAction.ToggleTaskCompletion -> {
                ReducerResult.stateAndEffect(
                    state = state,
                    effect = toggleTaskEffect(action.taskId)
                )
            }
            
            is ListAction.DeleteTask -> {
                ReducerResult.stateAndEffect(
                    state = state.copy(isLoading = true),
                    effect = deleteTaskEffect(action.taskId)
                )
            }
            
            is ListAction.TaskDeleted -> {
                ReducerResult.state(
                    state.copy(
                        tasks = state.tasks.filter { it.id != action.taskId },
                        isLoading = false
                    )
                )
            }
            
            ListAction.AddNewTask -> {
                ReducerResult.stateAndEffect(
                    state = state,
                    effect = navigateToAddTaskEffect()
                )
            }
            
            is ListAction.Delegate -> {
                // Delegate actions don't modify state
                ReducerResult.state(state)
            }
        }
    }
    
    private fun loadTasksEffect(): Effect<ListAction> = flow {
        try {
            delay(1000) // Simulate network delay
            val result = dependencies.fetchTasks()
            
            result.fold(
                onSuccess = { tasks ->
                    emit(ListAction.TasksLoaded(tasks))
                },
                onFailure = { error ->
                    emit(ListAction.LoadingFailed(error.message ?: "Unknown error"))
                }
            )
        } catch (e: Exception) {
            emit(ListAction.LoadingFailed(e.message ?: "Unknown error"))
        }
    }
    
    private fun toggleTaskEffect(taskId: String): Effect<ListAction> = flow {
        try {
            dependencies.toggleTaskCompletion(taskId)
            // Reload tasks after toggle
            emit(ListAction.LoadTasks)
        } catch (e: Exception) {
            emit(ListAction.LoadingFailed(e.message ?: "Failed to toggle task"))
        }
    }
    
    private fun deleteTaskEffect(taskId: String): Effect<ListAction> = flow {
        try {
            delay(500) // Simulate network delay
            dependencies.deleteTask(taskId)
            emit(ListAction.TaskDeleted(taskId))
        } catch (e: Exception) {
            emit(ListAction.LoadingFailed(e.message ?: "Failed to delete task"))
        }
    }
    
    private fun navigateToDetailEffect(taskId: String): Effect<ListAction> = flow {
        emit(ListAction.Delegate.NavigateToTaskDetail(taskId))
    }
    
    private fun navigateToAddTaskEffect(): Effect<ListAction> = flow {
        emit(ListAction.Delegate.NavigateToAddTask)
    }
}

/**
 * Mock implementation for testing
 */
class MockListDependencies : ListDependencies {
    private val tasks = mutableListOf(
        Task(id = "1", title = "Learn TCA", description = "Study The Composable Architecture", isCompleted = false),
        Task(id = "2", title = "Build App", description = "Create a sample app", isCompleted = false),
        Task(id = "3", title = "Write Tests", description = "Add unit tests", isCompleted = true)
    )
    
    override suspend fun fetchTasks(): Result<List<Task>> {
        return Result.success(tasks.toList())
    }
    
    override suspend fun toggleTaskCompletion(taskId: String): Result<Task> {
        val task = tasks.find { it.id == taskId } ?: return Result.failure(Exception("Task not found"))
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        tasks[tasks.indexOfFirst { it.id == taskId }] = updatedTask
        return Result.success(updatedTask)
    }
    
    override suspend fun deleteTask(taskId: String): Result<Unit> {
        tasks.removeAll { it.id == taskId }
        return Result.success(Unit)
    }
}
