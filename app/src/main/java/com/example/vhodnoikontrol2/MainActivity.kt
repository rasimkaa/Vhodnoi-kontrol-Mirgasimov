package com.example.vhodnoikontrol2

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ItemAdapter
    private val items = mutableListOf<Item>()
    private val prefsKey = "item_list"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        adapter = ItemAdapter(items, this::editItem, this::deleteItem)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.addButton).setOnClickListener { showAddDialog() }

        loadItems()

        val itemTouchHelper = ItemTouchHelper(object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                deleteItem(position)
            }
        })
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private fun showAddDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val nameInput = EditText(this).apply {
            hint = "Название"
        }
        val quantityInput = EditText(this).apply {
            hint = "Количество"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        layout.addView(nameInput)
        layout.addView(quantityInput)

        AlertDialog.Builder(this)
            .setTitle("Добавить товар")
            .setView(layout)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameInput.text.toString()
                val quantity = quantityInput.text.toString().toIntOrNull() ?: 0
                if (name.isNotEmpty()) {
                    items.add(Item(name, quantity))
                    adapter.notifyItemInserted(items.size - 1)
                    saveItems()
                } else {
                    Toast.makeText(this, "Название не может быть пустым", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun editItem(position: Int) {
        val item = items[position]
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
        }

        val nameInput = EditText(this).apply { setText(item.name) }
        val quantityInput = EditText(this).apply {
            setText(item.quantity.toString())
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        layout.addView(nameInput)
        layout.addView(quantityInput)

        AlertDialog.Builder(this)
            .setTitle("Редактировать товар")
            .setView(layout)
            .setPositiveButton("Сохранить") { _, _ ->
                item.name = nameInput.text.toString()
                item.quantity = quantityInput.text.toString().toIntOrNull() ?: item.quantity
                adapter.notifyItemChanged(position)
                saveItems()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun deleteItem(position: Int) {
        items.removeAt(position)
        adapter.notifyItemRemoved(position)
        saveItems()
    }

    private fun saveItems() {
        val prefs = getSharedPreferences("prefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(items)
        prefs.edit().putString(prefsKey, json).apply()
    }

    private fun loadItems() {
        val prefs = getSharedPreferences("prefs", Context.MODE_PRIVATE)
        val json = prefs.getString(prefsKey, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Item>>() {}.type
            items.addAll(Gson().fromJson(json, type))
        }
    }
}
