package com.example.my_uth_todo.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.example.my_uth_todo.data.ListTask
import com.example.my_uth_todo.data.sampleListTasks

class TaskViewModel : ViewModel() {
    val listTasks = mutableStateListOf<ListTask>()
    private var listenerRegistration: ListenerRegistration? = null

    private fun getUserId(userEmail: String): String {
        val authUid = FirebaseAuth.getInstance().currentUser?.uid
        if (!authUid.isNullOrBlank()) return authUid
        if (userEmail.isNotBlank() && userEmail != "guest@example.com") {
            return userEmail.replace(".", "_")
        }
        return "guest_user"
    }

    fun listenTasks(userEmail: String) {
        val uid = getUserId(userEmail)
        listenerRegistration?.remove()

        val db = FirebaseFirestore.getInstance()
        listenerRegistration = db.collection("users").document(uid).collection("tasks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val loaded = mutableListOf<ListTask>()
                    for (doc in snapshot.documents) {
                        val task = doc.toObject(ListTask::class.java)
                        if (task != null) loaded.add(task)
                    }
                    if (loaded.isNotEmpty()) {
                        val newSorted = loaded.sortedBy { it.id }
                        if (listTasks.toList() != newSorted) {
                            listTasks.clear()
                            listTasks.addAll(newSorted)
                        }
                    } else if (listTasks.isEmpty()) {
                        listTasks.clear()
                        listTasks.addAll(sampleListTasks)
                        saveTasks(userEmail)
                    }
                }
            }
    }

    fun saveTasks(userEmail: String) {
        val uid = getUserId(userEmail)
        val db = FirebaseFirestore.getInstance()
        val batch = db.batch()
        val tasksRef = db.collection("users").document(uid).collection("tasks")
        for (task in listTasks) {
            val docRef = tasksRef.document(task.id.toString())
            batch.set(docRef, task)
        }
        batch.commit()
    }

    fun updateTask(updated: ListTask, userEmail: String) {
        val index = listTasks.indexOfFirst { it.id == updated.id }
        if (index >= 0) {
            listTasks[index] = updated
        } else {
            listTasks.add(updated)
        }
        saveTasks(userEmail)
    }

    fun toggleTask(id: Int, userEmail: String) {
        val task = listTasks.firstOrNull { it.id == id } ?: return
        updateTask(task.copy(isDone = !task.isDone), userEmail)
    }

    fun deleteTask(id: Int, userEmail: String) {
        listTasks.removeAll { it.id == id }
        val uid = getUserId(userEmail)
        val db = FirebaseFirestore.getInstance()
        db.collection("users").document(uid).collection("tasks").document(id.toString())
            .delete()
        saveTasks(userEmail)
    }

    fun clearTasks() {
        listenerRegistration?.remove()
        listTasks.clear()
    }

    override fun onCleared() {
        super.onCleared()
        listenerRegistration?.remove()
    }
}
