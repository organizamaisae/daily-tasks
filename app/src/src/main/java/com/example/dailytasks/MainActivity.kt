package com.example.dailytasks

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var storage: TaskStorage
    private val data: MutableMap<String, MutableList<Task>> = mutableMapOf()

    private lateinit var adapter: TaskAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var summaryView: TextView

    private var currentDay: String = Days.today()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storage = TaskStorage(this)
        data.putAll(storage.load())

        recyclerView = findViewById(R.id.taskList)
        emptyView = findViewById(R.id.emptyView)
        summaryView = findViewById(R.id.daySummary)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = TaskAdapter(
            onToggle = { task -> toggleTask(task) },
            onDelete = { task -> confirmDelete(task) }
        )
        recyclerView.adapter = adapter

        val tabs = findViewById<TabLayout>(R.id.tabs)
        Days.ALL.forEach { day ->
            tabs.addTab(tabs.newTab().setText(Days.shortLabel(day)))
        }

        val todayIndex = Days.ALL.indexOf(Days.today()).coerceAtLeast(0)
        currentDay = Days.ALL[todayIndex]
        tabs.getTabAt(todayIndex)?.select()

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                currentDay = Days.ALL[tab.position]
                refresh()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        findViewById<FloatingActionButton>(R.id.addFab).setOnClickListener {
            showAddDialog()
        }

        refresh()
    }

    /** Atualiza a lista, o resumo e o estado vazio do dia selecionado. */
    private fun refresh() {
        val tasks: List<Task> = data[currentDay].orEmpty()
        adapter.submit(tasks)

        val done = tasks.count { it.done }
        summaryView.text = getString(
            R.string.day_summary,
            Days.fullLabel(currentDay),
            done,
            tasks.size
        )

        val isEmpty = tasks.isEmpty()
        emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
        recyclerView.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun toggleTask(task: Task) {
        val list = data[currentDay] ?: return
        val index = list.indexOfFirst { it.id == task.id }
        if (index == -1) return

        list[index] = list[index].copy(done = !list[index].done)
        persist()
        refresh()
    }

    private fun deleteTask(task: Task) {
        val list = data[currentDay] ?: return
        if (list.removeAll { it.id == task.id }) {
            persist()
            refresh()
        }
    }

    private fun confirmDelete(task: Task) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, task.title))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> deleteTask(task) }
            .show()
    }

    private fun showAddDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val input = view.findViewById<EditText>(R.id.taskInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.new_task_title, Days.fullLabel(currentDay)))
            .setView(view)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val text = input.text.toString().trim()
                if (text.isEmpty()) {
                    input.error = getString(R.string.empty_task_error)
                } else {
                    addTask(text)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun addTask(title: String) {
        val list = data.getOrPut(currentDay) { mutableListOf() }
        list.add(Task(id = UUID.randomUUID().toString(), title = title, done = false))
        persist()
        refresh()
        recyclerView.scrollToPosition(list.size - 1)
    }

    private fun persist() {
        storage.save(data)
    }
}