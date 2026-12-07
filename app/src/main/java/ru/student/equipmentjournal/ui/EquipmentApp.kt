package ru.student.equipmentjournal.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.student.equipmentjournal.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun date(value: Long) = SimpleDateFormat("dd.MM.yyyy", Locale("ru")).format(Date(value))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipmentApp(vm: EquipmentViewModel) {
    val nav = rememberNavController()
    val items by vm.equipment.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Все") }
    var status by remember { mutableStateOf("Все") }
    var condition by remember { mutableStateOf("Все") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Журнал оборудования", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { nav.navigate("edit/0") }) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить")
                    }
                }
            )
        },
        snackbarHost = {
            message?.let {
                Snackbar {
                    Text(it)
                    TextButton(onClick = vm::clearMessage) { Text("OK") }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "catalog",
            modifier = Modifier.padding(padding)
        ) {
            composable("catalog") {
                CatalogScreen(
                    items = items,
                    query = query,
                    onQuery = { query = it },
                    category = category,
                    onCategory = { category = it },
                    status = status,
                    onStatus = { status = it },
                    condition = condition,
                    onCondition = { condition = it },
                    onOpen = { nav.navigate("detail/$it") },
                    onAdd = { nav.navigate("edit/0") }
                )
            }
            composable(
                "detail/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                DetailScreen(
                    vm = vm,
                    id = id,
                    onBack = { nav.popBackStack() },
                    onEdit = { nav.navigate("edit/$id") }
                )
            }
            composable(
                "edit/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id") ?: 0L
                val existing = items.firstOrNull { it.id == id }
                EquipmentForm(
                    existing = existing,
                    onBack = { nav.popBackStack() },
                    onSave = { vm.save(it) { nav.popBackStack() } }
                )
            }
        }
    }
}

@Composable
private fun CatalogScreen(
    items: List<Equipment>,
    query: String,
    onQuery: (String) -> Unit,
    category: String,
    onCategory: (String) -> Unit,
    status: String,
    onStatus: (String) -> Unit,
    condition: String,
    onCondition: (String) -> Unit,
    onOpen: (Long) -> Unit,
    onAdd: () -> Unit
) {
    val categories = listOf("Все", "Ноутбук", "Проектор", "Инструмент", "Измерительный прибор", "Другое")
    val statuses = listOf("Все", "Доступно", "Выдано", "На обслуживании")
    val conditions = listOf("Все", "Исправно", "Имеются повреждения", "Требуется обслуживание")

    val filtered = items.filter {
        (it.name.contains(query, true) || it.inventoryNumber.contains(query, true)) &&
                (category == "Все" || it.category == category) &&
                (status == "Все" || it.status == status) &&
                (condition == "Все" || it.condition == condition)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Поиск по названию или номеру") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Text("Категория", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        ChoiceChips(categories, category, onCategory)

        Spacer(Modifier.height(10.dp))

        Text("Состояние", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        ChoiceChips(conditions, condition, onCondition)

        Spacer(Modifier.height(10.dp))

        Text("Статус", style = MaterialTheme.typography.labelLarge)
        Spacer(Modifier.height(4.dp))
        ChoiceChips(statuses, status, onStatus)

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                "Оборудование: ${filtered.size}",
                style = MaterialTheme.typography.titleMedium
            )
            TextButton(onClick = onAdd) { Text("Добавить") }
        }

        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Text(
                        if (items.isEmpty()) "Каталог пуст"
                        else "Ничего не найдено",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (items.isEmpty()) "Добавьте первую позицию оборудования"
                        else "Попробуйте изменить поиск или фильтры",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (items.isEmpty()) {
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onAdd) { Text("Добавить оборудование") }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        onClick = { onOpen(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(
                                item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Инв. № ${item.inventoryNumber} • ${item.category}")

                            Spacer(Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                AssistChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            item.status,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                                AssistChip(
                                    onClick = {},
                                    label = {
                                        Text(
                                            item.condition,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = { Text(option) }
            )
        }
    }
}

@Composable
private fun DetailScreen(
    vm: EquipmentViewModel,
    id: Long,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val items by vm.equipment.collectAsStateWithLifecycle()
    val item = items.firstOrNull { it.id == id }
    val history by vm.history(id).collectAsStateWithLifecycle(initialValue = emptyList())

    if (item == null) {
        Column(Modifier.padding(16.dp)) {
            Text("Оборудование не найдено")
            TextButton(onClick = onBack) { Text("Назад") }
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text(
                item.name,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        item.photoUri?.let { uri ->
            Spacer(Modifier.height(8.dp))
            AsyncImage(
                model = uri,
                contentDescription = "Фотография оборудования",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.height(12.dp))

        Text("Инвентарный номер: ${item.inventoryNumber}")
        Text("Категория: ${item.category}")
        Text("Состояние: ${item.condition}")
        Text("Статус: ${item.status}")

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEdit) { Text("Изменить") }
            if (item.status == "Выдано") {
                Button(onClick = { vm.returnItem(id) }) {
                    Text("Оформить возврат")
                }
            }
        }

        if (item.status == "Доступно") {
            Spacer(Modifier.height(12.dp))
            IssueForm(onIssue = { recipient, days -> vm.issue(id, recipient, days) })
        }

        Spacer(Modifier.height(20.dp))

        Text(
            "История операций",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        if (history.isEmpty()) {
            Text("Операций пока нет")
        } else {
            LazyColumn {
                items(history, key = { it.id }) { op ->
                    Card(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "${op.type} • ${op.recipient}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Выдано: ${date(op.issueDate)} • вернуть до: ${date(op.plannedReturnDate)}")
                            Text(
                                "Фактический возврат: ${op.actualReturnDate?.let(::date) ?: "не возвращено"}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IssueForm(onIssue: (String, Int) -> Unit) {
    var recipient by remember { mutableStateOf("") }
    var days by remember { mutableStateOf("7") }

    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Оформить выдачу", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = recipient,
                onValueChange = { recipient = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Получатель") },
                singleLine = true
            )

            OutlinedTextField(
                value = days,
                onValueChange = { days = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Срок возврата (дней)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Button(
                onClick = { onIssue(recipient, days.toIntOrNull() ?: 7) },
                modifier = Modifier.fillMaxWidth(),
                enabled = recipient.isNotBlank() && (days.toIntOrNull() ?: 0) > 0
            ) {
                Text("Подтвердить выдачу")
            }
        }
    }
}

@Composable
private fun EquipmentForm(
    existing: Equipment?,
    onBack: () -> Unit,
    onSave: (Equipment) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var number by remember(existing) { mutableStateOf(existing?.inventoryNumber ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "Ноутбук") }
    var condition by remember(existing) { mutableStateOf(existing?.condition ?: "Исправно") }
    var status by remember(existing) { mutableStateOf(existing?.status ?: "Доступно") }
    var photoUri by remember(existing) { mutableStateOf(existing?.photoUri) }

    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            photoUri = uri.toString()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (existing == null) "Новое оборудование" else "Редактирование",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value =  name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Название *") },
            singleLine = true,
            isError = name.isBlank(),
            supportingText = {
                if (name.isBlank()) {
                    Text("* Обязательное поле")
                }
            }
        )

        OutlinedTextField(
            value = number,
            onValueChange = { number = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Инвентарный номер") },
            singleLine = true,
            supportingText = {
                Text("Оставьте пустым — номер сгенерируется автоматически")
            }
        )

        Text("Категория", style = MaterialTheme.typography.labelLarge)
        ChoiceChips(
            options = listOf("Ноутбук", "Проектор", "Инструмент", "Измерительный прибор", "Другое"),
            selected = category,
            onSelect = { category = it }
        )

        Text("Состояние", style = MaterialTheme.typography.labelLarge)
        ChoiceChips(
            options = listOf("Исправно", "Имеются повреждения", "Требуется обслуживание"),
            selected = condition,
            onSelect = { condition = it }
        )

        Text("Статус", style = MaterialTheme.typography.labelLarge)
        if (existing?.status == "Выдано") {
            Text(
                "Выданное оборудование нельзя изменить на другой статус вручную. Оформите возврат.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            ChoiceChips(
                options = listOf("Доступно", "На обслуживании"),
                selected = status,
                onSelect = { status = it }
            )
        }

        OutlinedButton(
            onClick = { photoPicker.launch(arrayOf("image/*")) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (photoUri == null) "Выбрать фотографию" else "Изменить фотографию")
        }

        photoUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Выбранная фотография",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.weight(1f, fill = false))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("Отмена")
            }
            Button(
                onClick = {
                    val finalNumber = number.trim().ifBlank {
                        "INV-${System.currentTimeMillis().toString().takeLast(6)}"
                    }

                    onSave(
                        Equipment(
                            id = existing?.id ?: 0,
                            name = name.trim(),
                            inventoryNumber = finalNumber,
                            category = category,
                            condition = condition,
                            status = if (existing?.status == "Выдано") "Выдано" else status,
                            photoUri = photoUri,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Сохранить")
            }
        }
    }
}