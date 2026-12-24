package com.huey.applauncher

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.roundToInt

private data class AppItem(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : Activity() {

	private lateinit var input: EditText
	private lateinit var hintText: TextView
	private lateinit var clearButton: TextView
	private lateinit var listView: ListView
	private val apps = mutableListOf<AppItem>()
	private var matches = mutableListOf<AppItem>()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
		buildUi()
		loadApps()
		updateResults("")
		showKeyboard()
	}

	override fun onWindowFocusChanged(hasFocus: Boolean) {
		super.onWindowFocusChanged(hasFocus)
		if (hasFocus) showKeyboard()
	}

	private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()

	private fun buildUi() {
		val root = LinearLayout(this).apply {
			orientation = LinearLayout.VERTICAL
			gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
			setBackgroundColor(Color.argb(155, 10, 12, 18))
			setOnClickListener { finish() }
			layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
		}

		val card = LinearLayout(this).apply {
			orientation = LinearLayout.VERTICAL
			layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
				setMargins(dp(20), dp(72), dp(20), dp(20))
			}
			background = GradientDrawable().apply {
				setColor(Color.rgb(30, 32, 38))
				cornerRadius = dp(16).toFloat()
				setStroke(1, Color.argb(60, 255, 255, 255))
			}
			setPadding(dp(14), dp(8), dp(14), dp(10))
			setOnClickListener { }
		}

		val inputRow = LinearLayout(this).apply {
			orientation = LinearLayout.HORIZONTAL
			gravity = Gravity.CENTER_VERTICAL
			layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(52))
		}

		input = EditText(this).apply {
			hint = "输入应用名称或关键字"
			setHintTextColor(Color.argb(150, 255, 255, 255))
			setTextColor(Color.WHITE)
			textSize = 17f
			isSingleLine = true
			background = null
			inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
			imeOptions = EditorInfo.IME_ACTION_SEARCH or EditorInfo.IME_FLAG_NO_EXTRACT_UI
			layoutParams = LinearLayout.LayoutParams(0, MATCH_PARENT, 1f)
			setOnEditorActionListener { _, actionId, event ->
				if (event != null) {
					if (event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {
						submit()
						true
					} else false
				} else if (actionId == EditorInfo.IME_ACTION_SEARCH ||
					actionId == EditorInfo.IME_ACTION_GO ||
					actionId == EditorInfo.IME_ACTION_DONE ||
					actionId == EditorInfo.IME_ACTION_UNSPECIFIED
				) {
					submit()
					true
				} else false
			}
			setOnKeyListener { _, keyCode, event ->
				if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_UP) {
					submit()
					true
				} else false
			}
		}

		clearButton = TextView(this).apply {
			text = "✕"
			textSize = 16f
			setTextColor(Color.argb(160, 255, 255, 255))
			gravity = Gravity.CENTER
			layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
			visibility = View.GONE
			setOnClickListener {
				input.setText("")
				showKeyboard()
			}
		}

		inputRow.addView(input)
		inputRow.addView(clearButton)
		card.addView(inputRow)

		hintText = TextView(this).apply {
			text = "输入应用名称或关键字，回车打开"
			textSize = 13f
			setTextColor(Color.argb(140, 255, 255, 255))
			layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
				topMargin = dp(2)
			}
		}
		card.addView(hintText)

		listView = ListView(this).apply {
			divider = GradientDrawable().apply {
				setColor(Color.argb(40, 255, 255, 255))
				setSize(1, 1)
			}
			dividerHeight = 1
			cacheColorHint = Color.TRANSPARENT
			layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(260))
			visibility = View.GONE
			setOnItemClickListener { _, _, position, _ -> launch(matches[position]) }
		}
		card.addView(listView)

		input.addTextChangedListener(object : TextWatcher {
			override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
			override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
			override fun afterTextChanged(s: Editable?) {
				clearButton.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
				updateResults(s?.toString() ?: "")
			}
		})

		root.addView(card)
		setContentView(root)
	}

	private fun loadApps() {
		val pm = packageManager
		val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
		for (info in pm.queryIntentActivities(intent, 0)) {
			val pkg = info.activityInfo.packageName
			if (pkg == packageName) continue
			val label = info.loadLabel(pm).toString().trim().ifEmpty { pkg }
			apps.add(AppItem(label, pkg, info.loadIcon(pm)))
		}
		apps.sortBy { it.label.lowercase() }
	}

	private fun updateResults(query: String) {
		val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { it.lowercase() }
		matches = if (tokens.isEmpty()) {
			apps.toMutableList()
		} else {
			apps.filter { app ->
				val hay = app.label.lowercase()
				tokens.all { hay.contains(it) }
			}.sortedWith(
				compareBy<AppItem> { app ->
					val hay = app.label.lowercase()
					when {
						hay.startsWith(tokens.first()) -> 0
						hay.contains(tokens.first()) -> 1
						else -> 2
					}
				}.thenBy { it.label.lowercase() }
			).toMutableList()
		}

		if (tokens.isEmpty()) {
			listView.visibility = View.GONE
			hintText.text = "输入应用名称或关键字，回车打开"
		} else if (matches.isEmpty()) {
			listView.visibility = View.GONE
			hintText.text = "没有找到匹配的应用"
		} else {
			hintText.text = "共 ${matches.size} 个结果，点选打开"
			listView.adapter = AppListAdapter(matches)
			listView.visibility = View.VISIBLE
		}
	}

	private fun submit() {
		if (isFinishing) return
		val query = input.text.toString().trim()
		if (query.isEmpty()) return
		updateResults(query)
		when (matches.size) {
			1 -> launch(matches[0])
			0 -> Toast.makeText(this, "没有找到匹配的应用", Toast.LENGTH_SHORT).show()
			else -> hintText.text = "共 ${matches.size} 个结果，请从列表选择"
		}
	}

	private fun launch(app: AppItem) {
		if (isFinishing) return
		val intent = packageManager.getLaunchIntentForPackage(app.packageName)
		if (intent == null) {
			Toast.makeText(this, "无法打开 ${app.label}", Toast.LENGTH_SHORT).show()
			return
		}
		intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
		startActivity(intent)
		finish()
	}

	private fun showKeyboard() {
		input.requestFocus()
		val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
		imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
		input.postDelayed({
			if (!isFinishing) {
				input.requestFocus()
				imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
			}
		}, 150)
	}

	private inner class AppListAdapter(private val items: List<AppItem>) : BaseAdapter() {
		override fun getCount() = items.size
		override fun getItem(position: Int) = items[position]
		override fun getItemId(position: Int) = position.toLong()

		override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
			val view = convertView ?: LinearLayout(parent.context).apply {
				orientation = LinearLayout.HORIZONTAL
				gravity = Gravity.CENTER_VERTICAL
				setPadding(dp(6), dp(8), dp(6), dp(8))
				val icon = ImageView(context).apply {
					layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
					scaleType = ImageView.ScaleType.FIT_CENTER
				}
				val texts = LinearLayout(context).apply {
					orientation = LinearLayout.VERTICAL
					layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
						leftMargin = dp(12)
					}
				}
				val name = TextView(context).apply {
					textSize = 15f
					setTextColor(Color.WHITE)
					maxLines = 1
					ellipsize = TextUtils.TruncateAt.END
				}
				val pkg = TextView(context).apply {
					textSize = 11f
					setTextColor(Color.argb(130, 255, 255, 255))
					maxLines = 1
					ellipsize = TextUtils.TruncateAt.END
				}
				texts.addView(name)
				texts.addView(pkg)
				addView(icon)
				addView(texts)
				tag = Holder(icon, name, pkg)
			}
			val holder = view.tag as Holder
			val item = items[position]
			holder.icon.setImageDrawable(item.icon)
			holder.name.text = item.label
			holder.pkg.text = item.packageName
			return view
		}
	}

	private class Holder(val icon: ImageView, val name: TextView, val pkg: TextView)
}
