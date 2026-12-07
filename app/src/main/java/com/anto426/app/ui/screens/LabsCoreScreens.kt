package com.anto426.app.ui.screens

import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetGroup
import com.anto426.liquidmonet.components.cards.insetgroup.LiquidInsetRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anto426.app.demo.DemoSettingsState
import com.anto426.app.demo.demoPaletteOptions
import com.anto426.app.navigation.DemoRoute
import com.anto426.app.screens.DemoAnimatedSection
import com.anto426.app.ui.components.DemoScreenColumn
import com.anto426.liquidmonet.components.buttons.button.LiquidButton
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonSize
import com.anto426.liquidmonet.components.buttons.button.LiquidButtonVariant
import com.anto426.liquidmonet.components.buttons.buttongroup.LiquidButtonGroup
import com.anto426.liquidmonet.components.buttons.buttongroup.LiquidButtonGroupItem
import com.anto426.liquidmonet.components.buttons.buttongroup.LiquidButtonGroupMode
import com.anto426.liquidmonet.components.buttons.buttongroup.LiquidButtonGroupStyle
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFabMenuItem
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFabSize
import com.anto426.liquidmonet.components.buttons.floatingactionbutton.LiquidFloatingActionButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButton
import com.anto426.liquidmonet.components.buttons.iconbutton.LiquidIconButtonVariant
import com.anto426.liquidmonet.components.buttons.splitbutton.LiquidSplitButton
import com.anto426.liquidmonet.components.display.divider.LiquidDivider
import com.anto426.liquidmonet.components.display.divider.LiquidHorizontalDivider
import com.anto426.liquidmonet.components.feedback.banner.LiquidBanner
import com.anto426.liquidmonet.components.feedback.banner.LiquidBannerTone
import com.anto426.liquidmonet.components.feedback.toast.state.LiquidToastState
import com.anto426.liquidmonet.components.inputs.autocomplete.LiquidAutocompleteField
import com.anto426.liquidmonet.components.inputs.numberfield.LiquidNumberField
import com.anto426.liquidmonet.components.inputs.otpinput.LiquidOtpInput
import com.anto426.liquidmonet.components.inputs.pinpad.LiquidPinPad
import com.anto426.liquidmonet.components.inputs.searchbar.LiquidSearchBar
import com.anto426.liquidmonet.components.inputs.taginput.LiquidTagInput
import com.anto426.liquidmonet.components.inputs.textfield.LiquidTextField
import com.anto426.liquidmonet.components.inputs.textfield.LiquidTextFieldType
import com.anto426.liquidmonet.components.menu.menuitem.LiquidMenuItem
import com.anto426.liquidmonet.components.navigation.floatingtoolbar.LiquidFloatingToolbar
import com.anto426.liquidmonet.components.navigation.floatingtoolbar.LiquidToolbarAction
import com.anto426.liquidmonet.components.pickers.colorpicker.LiquidColorPickerDialog
import com.anto426.liquidmonet.components.pickers.datepicker.LiquidDatePickerDialog
import com.anto426.liquidmonet.components.pickers.datepicker.LiquidDatePickerField
import com.anto426.liquidmonet.components.pickers.datepicker.LiquidDateRange
import com.anto426.liquidmonet.components.pickers.paletteselector.LiquidPaletteSelector
import com.anto426.liquidmonet.components.pickers.timepicker.LiquidTimePickerDialog
import com.anto426.liquidmonet.components.pickers.timepicker.LiquidTimePickerField
import com.anto426.liquidmonet.components.selection.checkbox.LiquidCheckbox
import com.anto426.liquidmonet.components.selection.chip.LiquidChip
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroup
import com.anto426.liquidmonet.components.selection.chip.LiquidChipGroupLayout
import com.anto426.liquidmonet.components.selection.radiobutton.LiquidRadioButton
import com.anto426.liquidmonet.components.selection.rangeslider.LiquidRangeSlider
import com.anto426.liquidmonet.components.selection.ratingbar.LiquidRatingBar
import com.anto426.liquidmonet.components.selection.segmentedcontrol.LiquidSegment
import com.anto426.liquidmonet.components.selection.segmentedcontrol.LiquidSegmentedControl
import com.anto426.liquidmonet.components.selection.select.LiquidSelect
import com.anto426.liquidmonet.components.selection.select.LiquidSelectOption
import com.anto426.liquidmonet.components.selection.slider.LiquidSlider
import com.anto426.liquidmonet.components.selection.stepper.LiquidStepper
import com.anto426.liquidmonet.components.selection.switch.LiquidSwitch
import com.anto426.liquidmonet.icons.LiquidIcons
import com.kyant.backdrop.Backdrop
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.math.roundToInt
import kotlin.time.Clock

// ---------------------------------------------------------------------------
// 1. LAB PULSANTI & AZIONI
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabButtonsScreen(
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    var isLoading by remember { mutableStateOf(false) }
    var toolbarIdx by remember { mutableIntStateOf(0) }
    var showBanner by remember { mutableStateOf(true) }
    var groupSelection by remember { mutableStateOf(setOf(0, 2)) }
    var dockedGroupIndex by remember { mutableIntStateOf(1) }
    var extendedFabOpen by remember { mutableStateOf(true) }
    var fabMenuOpen by remember { mutableStateOf(false) }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Varianti LiquidButton",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidButton(
                            text = "Primary",
                            leadingIcon = { Icon(LiquidIcons.Check, null, Modifier.size(16.dp)) },
                            onClick = { toastState.show("Azione Primary", icon = LiquidIcons.Check) },
                            variant = LiquidButtonVariant.Primary,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidButton(
                            text = "Tonal",
                            leadingIcon = { Icon(LiquidIcons.Sparkles, null, Modifier.size(16.dp)) },
                            onClick = { toastState.show("Azione Tonal", icon = LiquidIcons.Sparkles) },
                            variant = LiquidButtonVariant.Tonal,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidButton(
                            text = "Outlined",
                            onClick = { toastState.show("Azione Outlined", icon = LiquidIcons.Info) },
                            variant = LiquidButtonVariant.Outlined,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                        LiquidButton(
                            text = "Glass",
                            onClick = { toastState.show("Azione Glass", icon = LiquidIcons.Sparkles) },
                            variant = LiquidButtonVariant.Glass,
                            backdrop = backdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LiquidDivider()
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LiquidButton(
                            text = "Small",
                            size = LiquidButtonSize.Small,
                            onClick = {},
                            backdrop = backdrop,
                        )
                        LiquidButton(
                            text = "Medium",
                            size = LiquidButtonSize.Medium,
                            onClick = {},
                            backdrop = backdrop,
                        )
                        LiquidButton(
                            text = if (isLoading) "Carico..." else "Stato Loading",
                            isLoading = isLoading,
                            onClick = { isLoading = !isLoading },
                            variant = LiquidButtonVariant.Tonal,
                            backdrop = backdrop,
                        )
                        LiquidButton(
                            text = "Disabilitato",
                            enabled = false,
                            onClick = {},
                            backdrop = backdrop,
                        )
                    }
                }
        }
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Icon Button & FAB",
                contentPadding = PaddingValues(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidIconButton(
                            icon = LiquidIcons.Sparkles,
                            onClick = { toastState.show("IconButton Standard") },
                            variant = LiquidIconButtonVariant.Standard,
                            backdrop = backdrop,
                        )
                        LiquidIconButton(
                            icon = LiquidIcons.Share,
                            onClick = { toastState.show("IconButton TopBar") },
                            variant = LiquidIconButtonVariant.TopBarAction,
                            backdrop = backdrop,
                        )
                        LiquidIconButton(
                            icon = LiquidIcons.Check,
                            onClick = { toastState.show("IconButton Ghost") },
                            variant = LiquidIconButtonVariant.Ghost,
                            backdrop = backdrop,
                        )
                    }
                    LiquidFloatingActionButton(
                        onClick = { toastState.show("FAB premuto", icon = LiquidIcons.Add) },
                        backdrop = backdrop,
                    ) {
                        Icon(LiquidIcons.Add, contentDescription = "Aggiungi", modifier = Modifier.size(22.dp))
                    }
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Expressive: SplitButton, ButtonGroup & FAB",
                subtitle = "Controlli Material 3 Expressive con morphing degli angoli interni.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LiquidSplitButton(
                            text = "Salva",
                            leadingIcon = LiquidIcons.Download,
                            onPrimaryClick = { toastState.show("Salvataggio rapido", icon = LiquidIcons.Check) },
                            backdrop = backdrop,
                        ) { dismiss ->
                            LiquidMenuItem(text = "Esporta PDF", icon = LiquidIcons.Folder, onClick = { dismiss(); toastState.show("Esporta PDF") })
                            LiquidMenuItem(text = "Condividi link", icon = LiquidIcons.Link, onClick = { dismiss(); toastState.show("Link copiato") })
                        }
                        LiquidFloatingActionButton(
                            text = "Nuovo",
                            icon = LiquidIcons.Add,
                            expanded = extendedFabOpen,
                            onClick = { extendedFabOpen = !extendedFabOpen },
                            fabSize = LiquidFabSize.Small,
                            backdrop = backdrop,
                        )
                    }

                    LiquidButtonGroup(
                        items = listOf(
                            LiquidButtonGroupItem("Pin", LiquidIcons.PushPin),
                            LiquidButtonGroupItem("Archivia", LiquidIcons.Archive),
                            LiquidButtonGroupItem("Preferiti", LiquidIcons.Favorite),
                        ),
                        selectedIndices = groupSelection,
                        onSelectionChange = { groupSelection = it },
                        mode = LiquidButtonGroupMode.MultiSelect,
                        style = LiquidButtonGroupStyle.Connected,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    LiquidButtonGroup(
                        items = listOf(
                            LiquidButtonGroupItem("Giorno"),
                            LiquidButtonGroupItem("Settimana"),
                            LiquidButtonGroupItem("Mese"),
                        ),
                        selectedIndex = dockedGroupIndex,
                        onSelectIndex = { dockedGroupIndex = it },
                        style = LiquidButtonGroupStyle.Docked,
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    LiquidButtonGroup(
                        items = listOf(
                            LiquidButtonGroupItem("Copia", LiquidIcons.Copy),
                            LiquidButtonGroupItem("Condividi", LiquidIcons.Share),
                            LiquidButtonGroupItem("Esporta", LiquidIcons.Download),
                        ),
                        selectedIndices = emptySet(),
                        onSelectionChange = {},
                        mode = LiquidButtonGroupMode.Action,
                        onActionClick = { idx ->
                            val action = listOf("Copiato", "Condiviso", "Esportato")[idx]
                            toastState.show("Azione gruppo", action, LiquidIcons.Check)
                        },
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            LiquidFloatingActionButton(
                                onClick = { toastState.show("FAB Small") },
                                fabSize = LiquidFabSize.Small,
                                backdrop = backdrop,
                            ) { Icon(LiquidIcons.Edit, null, Modifier.size(18.dp)) }
                            LiquidFloatingActionButton(
                                onClick = { toastState.show("FAB Medium") },
                                fabSize = LiquidFabSize.Medium,
                                backdrop = backdrop,
                            ) { Icon(LiquidIcons.Add, null, Modifier.size(24.dp)) }
                        }
                        LiquidFloatingActionButton(
                            expanded = fabMenuOpen,
                            onExpandedChange = { fabMenuOpen = it },
                            menuItems = listOf(
                                LiquidFabMenuItem("Scansiona", LiquidIcons.QrCode) { toastState.show("Scansione QR") },
                                LiquidFabMenuItem("Carica file", LiquidIcons.Upload) { toastState.show("Upload avviato") },
                                LiquidFabMenuItem("Nuova nota", LiquidIcons.Edit) { toastState.show("Nuova nota") },
                            ),
                            backdrop = backdrop,
                        )
                    }
                }
            }
        }

        DemoAnimatedSection(order = 3) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                LiquidFloatingToolbar(
                    actions = listOf(
                        LiquidToolbarAction(LiquidIcons.Edit, "Modifica", { toolbarIdx = 0 }, selected = toolbarIdx == 0),
                        LiquidToolbarAction(LiquidIcons.Copy, "Copia", { toolbarIdx = 1 }, selected = toolbarIdx == 1),
                        LiquidToolbarAction(LiquidIcons.Share, "Condividi", { toolbarIdx = 2 }, selected = toolbarIdx == 2),
                        LiquidToolbarAction(LiquidIcons.Delete, "Elimina", { toolbarIdx = 3 }, selected = toolbarIdx == 3, destructive = true),
                    ),
                    backdrop = backdrop,
                )

                LiquidBanner(
                    title = "Banner contestuale in vetro",
                    message = "Supporta toni semantici armonizzati con Monet, azione rapida e chiusura.",
                    visible = showBanner,
                    tone = LiquidBannerTone.Success,
                    actionLabel = "Azione",
                    onActionClick = { toastState.show("Azione banner eseguita", icon = LiquidIcons.Check) },
                    onDismiss = { showBanner = false },
                    backdrop = backdrop,
                )
                if (!showBanner) {
                    LiquidButton(
                        text = "Mostra di nuovo il banner",
                        onClick = { showBanner = true },
                        variant = LiquidButtonVariant.Tonal,
                        size = LiquidButtonSize.Small,
                        backdrop = backdrop,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. LAB INPUT & FORM
// ---------------------------------------------------------------------------

@Composable
fun LabInputsScreen(
    toastState: LiquidToastState,
    backdrop: Backdrop,
) {
    var searchVal by remember { mutableStateOf("") }
    var textVal by remember { mutableStateOf("Liquid Monet 2.0") }
    var passwordVal by remember { mutableStateOf("Glass2026!") }
    var emailVal by remember { mutableStateOf("studio@liquidmonet.dev") }
    var notesVal by remember { mutableStateOf("Superficie ottica adattiva con bordi bilanciati.") }
    var readOnly by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("4268") }
    var amount by remember { mutableDoubleStateOf(24.50) }
    var tags by remember { mutableStateOf(listOf("Liquid", "Monet", "KMP")) }
    var pinValue by remember { mutableStateOf("") }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidSearchBar(
                query = searchVal,
                onQueryChange = { searchVal = it },
                placeholderText = "Cerca nel modulo input...",
                backdrop = backdrop,
            )
        }

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Campi Testo",
                subtitle = "Ogni campo include lo Split Clear dinamico integrato e validazione dedicata.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LiquidTextField(
                        value = textVal,
                        onValueChange = { textVal = it },
                        label = "Nome progetto",
                        readOnly = readOnly,
                        backdrop = backdrop,
                    )
                    LiquidTextField(
                        value = passwordVal,
                        onValueChange = { passwordVal = it },
                        label = "Password",
                        type = LiquidTextFieldType.Password,
                        readOnly = readOnly,
                        backdrop = backdrop,
                    )
                    LiquidTextField(
                        value = emailVal,
                        onValueChange = { emailVal = it },
                        label = "Email",
                        type = LiquidTextFieldType.Email,
                        readOnly = readOnly,
                        backdrop = backdrop,
                    )
                    LiquidTextField(
                        value = notesVal,
                        onValueChange = { notesVal = it },
                        label = "Note multilinea",
                        type = LiquidTextFieldType.TextArea,
                        readOnly = readOnly,
                        backdrop = backdrop,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Modalità sola lettura", style = MaterialTheme.typography.bodyMedium)
                        LiquidSwitch(checked = readOnly, onCheckedChange = { readOnly = it }, backdrop = backdrop)
                    }
                }
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "NumberField & TagInput",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LiquidNumberField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = "Importo preciso",
                        prefix = "€ ",
                        step = 0.5,
                        decimals = 2,
                        range = 0.0..500.0,
                        backdrop = backdrop,
                    )
                    LiquidTagInput(
                        tags = tags,
                        onTagsChange = { tags = it },
                        label = "Tag modulo",
                        suggestions = listOf("AGSL", "Compose", "Android", "iOS"),
                        maxTags = 6,
                        backdrop = backdrop,
                    )
                }
        }
        }

        DemoAnimatedSection(order = 3) {
            var autoQuery by remember { mutableStateOf("") }
            val sdkComponents = remember {
                listOf(
                    "LiquidColorPicker",
                    "LiquidDateRangePicker",
                    "LiquidAutocompleteField",
                    "LiquidMultiSelect",
                    "LiquidNavigationRail",
                    "LiquidActionSheet",
                    "LiquidGauge",
                    "LiquidSparkline",
                    "LiquidTimeline",
                    "LiquidImageViewer",
                )
            }
            LiquidInsetGroup(
                title = "LiquidAutocompleteField",
                subtitle = "Suggerimenti live con evidenziazione della query e gestione IME sicura.",
                contentPadding = PaddingValues(16.dp),
            ) {
                LiquidAutocompleteField(
                    value = autoQuery,
                    onValueChange = { autoQuery = it },
                    suggestions = sdkComponents,
                    onSuggestionSelected = { chosen ->
                        toastState.show("Selezionato: $chosen", icon = LiquidIcons.Sparkles)
                    },
                    label = "Cerca componente SDK",
                    placeholder = "Digita es. Liquid...",
                    showAllWhenBlank = true,
                    backdrop = backdrop,
                )
            }
        }

        DemoAnimatedSection(order = 4) {
            LiquidInsetGroup(
                title = "OTP & PinPad",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    LiquidOtpInput(
                        otpValue = otpCode,
                        onOtpChange = { otpCode = it },
                        length = 4,
                        backdrop = backdrop,
                    )
                    LiquidDivider()
                    LiquidPinPad(
                        value = pinValue,
                        onValueChange = { pinValue = it },
                        maxLength = 4,
                        onComplete = { completed ->
                            toastState.show("PIN inserito: $completed", icon = LiquidIcons.Lock)
                            pinValue = ""
                        },
                        keySize = 62.dp,
                        keySpacing = 12.dp,
                        backdrop = backdrop,
                    )
                }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. LAB SELETTORI & CHIP LIQUIDI AD ACQUA
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabSelectionScreen(
    backdrop: Backdrop,
) {
    var sharedChipIndex by remember { mutableIntStateOf(0) }
    var floatingChipIndex by remember { mutableIntStateOf(1) }
    var multiChips by remember { mutableStateOf(setOf("Monet M3", "AGSL")) }
    var segmentIdx by remember { mutableIntStateOf(0) }
    var switchOn by remember { mutableStateOf(true) }
    var checkboxOn by remember { mutableStateOf(true) }
    var radioIdx by remember { mutableIntStateOf(0) }
    var sliderVal by remember { mutableFloatStateOf(0.64f) }
    var rangeVal by remember { mutableStateOf(0.22f..0.78f) }
    var selectedOpt by remember { mutableStateOf("Ottica Ultra") }
    var rating by remember { mutableIntStateOf(4) }
    var stepperVal by remember { mutableIntStateOf(6) }

    DemoScreenColumn {
        // 1. Water Chips inside Shared Card Container (multi-row glide)
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Chip Liquidi Condivisi (Inside Card)",
                subtitle = "La goccia scivola tra i chip anche su righe diverse con profilo fluido continuo.",
                contentPadding = PaddingValues(16.dp),
            ) {
                LiquidChipGroup {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Cristallo", "Rifrazione", "Caustiche", "Satinato", "Monet M3", "Ultra 120Hz").forEachIndexed { idx, label ->
                            LiquidChip(
                                label = label,
                                selected = sharedChipIndex == idx,
                                onClick = { sharedChipIndex = idx },
                                backdrop = backdrop,
                            )
                        }
                    }
                }
        }
        }

        // 2. Floating Water Chips (outside card — Independent mode)
        DemoAnimatedSection(order = 1) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "CHIP LIQUIDI INDIPENDENTI (SU SFONDO LIVE)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LiquidChipGroup {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("Tutti", "Ottica", "Colore", "Motion", "Dati").forEachIndexed { idx, label ->
                            LiquidChip(
                                label = label,
                                selected = floatingChipIndex == idx,
                                onClick = { floatingChipIndex = idx },
                                backdrop = backdrop,
                            )
                        }
                    }
                }
            }
        }

        // 3. Multi-select Chip Group & Segmented Control
        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup(
                title = "Multi-Selezione & Segmented Control",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LiquidChipGroup(
                        items = listOf("Monet M3", "AGSL", "Snell", "120Hz"),
                        selectedItems = multiChips,
                        onSelectionChange = { multiChips = it },
                        label = { it },
                        allLabel = "Tutti",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LiquidDivider()
                    LiquidSegmentedControl(
                        segments = listOf(
                            LiquidSegment("Giorno"),
                            LiquidSegment("Settimana"),
                            LiquidSegment("Mese"),
                        ),
                        selectedIndex = segmentIdx,
                        onSegmentSelected = { segmentIdx = it },
                        backdrop = backdrop,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
        }
        }

        // 4. Switch, Checkbox, Radio
        DemoAnimatedSection(order = 3) {
            LiquidInsetGroup(
                title = "Toggle, Checkbox & Radio",
            ) {
                LiquidInsetRow(
                    title = "LiquidSwitch",
                    subtitle = if (switchOn) "Attivo" else "Disattivo",
                    trailingContent = { LiquidSwitch(checked = switchOn, onCheckedChange = { switchOn = it }, backdrop = backdrop) },
                )
                LiquidInsetRow(
                    title = "LiquidCheckbox",
                    subtitle = "Sincronizzazione ottica automatica",
                    trailingContent = { LiquidCheckbox(checked = checkboxOn, onCheckedChange = { checkboxOn = it }, backdrop = backdrop) },
                )
                listOf("Profilo Bilanciato", "Profilo Prestazioni", "Profilo Risparmio").forEachIndexed { idx, label ->
                    LiquidInsetRow(
                        title = label,
                        showDivider = idx < 2,
                        onClick = { radioIdx = idx },
                        trailingContent = {
                            LiquidRadioButton(selected = radioIdx == idx, onClick = { radioIdx = idx }, backdrop = backdrop)
                        },
                    )
                }
        }
        }

        // 5. Sliders, Select, Rating, Stepper
        DemoAnimatedSection(order = 4) {
            LiquidInsetGroup(
                title = "Slider, Select, Rating & Stepper",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Slider continuo", style = MaterialTheme.typography.bodyMedium)
                        Text("${(sliderVal * 100f).roundToInt()}%", fontWeight = FontWeight.Bold)
                    }
                    LiquidSlider(value = sliderVal, onValueChange = { sliderVal = it }, backdrop = backdrop)

                    LiquidDivider()

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Range Slider", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${(rangeVal.start * 100f).roundToInt()} – ${(rangeVal.endInclusive * 100f).roundToInt()}",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    LiquidRangeSlider(value = rangeVal, onValueChange = { rangeVal = it }, backdrop = backdrop)

                    LiquidDivider()

                    LiquidSelect(
                        items = listOf("Ottica Minima", "Ottica Bilanciata", "Ottica Alta", "Ottica Ultra"),
                        selectedItem = selectedOpt,
                        onItemSelected = { selectedOpt = it },
                        label = "Qualità preferita",
                        leadingIcon = LiquidIcons.Sparkles,
                        backdrop = backdrop,
                    )

                    LiquidDivider()

                    var selectedTags by remember { mutableStateOf(setOf("agsl", "monet")) }
                    LiquidSelect(
                        options = listOf(
                            LiquidSelectOption("agsl", "Rifrazione AGSL", "Shader ottico Snell 3D"),
                            LiquidSelectOption("monet", "Armonia Monet", "Palette dinamica M3"),
                            LiquidSelectOption("kmp", "KMP Cross-Platform", "Android + iOS + Desktop"),
                            LiquidSelectOption("motion", "Fisica a Molla", "Spring adattivo & reduceMotion"),
                        ),
                        selectedValues = selectedTags,
                        onSelectionChange = { selectedTags = it },
                        label = "LiquidSelect (Multi)",
                        placeholder = "Scegli funzionalità...",
                        selectAllLabel = "Seleziona tutti",
                        clearAllLabel = "Azzera",
                        doneLabel = "Applica",
                        backdrop = backdrop,
                    )

                    LiquidDivider()

                    var stripFilter by remember { mutableIntStateOf(0) }
                    Text("LiquidChipGroup (HorizontalScroll)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LiquidChipGroup(
                        layout = LiquidChipGroupLayout.HorizontalScroll,
                        clipToBounds = true,
                        fullBleed = false,
                    ) {
                        listOf("Tutti", "Vetro", "Motion", "Dati", "Navigazione", "Media").forEachIndexed { idx, tag ->
                            LiquidChip(
                                label = tag,
                                selected = stripFilter == idx,
                                onClick = { stripFilter = idx },
                                backdrop = backdrop,
                            )
                        }
                    }

                    LiquidDivider()

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LiquidRatingBar(
                            rating = rating,
                            onRatingChanged = { rating = it },
                            backdrop = backdrop,
                        )
                        LiquidStepper(
                            value = stepperVal,
                            onValueChange = { stepperVal = it },
                            label = "Quantità",
                            minValue = 0,
                            maxValue = 20,
                            backdrop = backdrop,
                        )
                    }
                }
        }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. LAB PICKER
// ---------------------------------------------------------------------------

@Composable
fun LabPickersScreen(
    settings: DemoSettingsState,
    toastState: LiquidToastState,
    backdrop: Backdrop,
    onNavigate: (DemoRoute) -> Unit,
) {
    val today = remember { Clock.System.todayIn(TimeZone.currentSystemDefault()) }
    var selectedDate by remember { mutableStateOf<LocalDate?>(today) }
    var selectedHour by remember { mutableIntStateOf(14) }
    var selectedMinute by remember { mutableIntStateOf(30) }
    var dateDialogOpen by remember { mutableStateOf(false) }
    var timeDialogOpen by remember { mutableStateOf(false) }
    var dateRange by remember { mutableStateOf(LiquidDateRange(start = today, end = null)) }
    var colorDialogOpen by remember { mutableStateOf(false) }

    DemoScreenColumn {
        DemoAnimatedSection(order = 0) {
            LiquidInsetGroup(
                title = "Data & Ora",
                subtitle = "Campi in vetro collegati ai rispettivi dialog modali.",
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        LiquidDatePickerField(
                            selectedDate = selectedDate,
                            onClick = { dateDialogOpen = true },
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        LiquidTimePickerField(
                            selectedHour = selectedHour,
                            selectedMinute = selectedMinute,
                            onClick = { timeDialogOpen = true },
                            backdrop = backdrop,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Text(
                        text = "Selezione: ${selectedDate ?: "—"} · ${selectedHour.toString().padStart(2, '0')}:${selectedMinute.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LiquidDivider()
                    LiquidDatePickerField(
                        range = dateRange,
                        onRangeChange = {
                            dateRange = it
                            toastState.show("Intervallo: ${it.formatCompact()}", icon = LiquidIcons.DateRange)
                        },
                        label = "LiquidDatePickerField (Range)",
                        placeholder = "Seleziona inizio – fine",
                        backdrop = backdrop,
                    )
                    LiquidButton(
                        text = "Apri LiquidColorPickerDialog",
                        leadingIcon = { Icon(LiquidIcons.Palette, null, Modifier.size(16.dp)) },
                        onClick = { colorDialogOpen = true },
                        variant = LiquidButtonVariant.Tonal,
                        size = LiquidButtonSize.Small,
                        backdrop = backdrop,
                    )
                }
        }
        }

        LiquidColorPickerDialog(
            visible = colorDialogOpen,
            initialColor = settings.activeSeedColor,
            onColorSelected = { chosen ->
                settings.selectCustomColor(chosen)
                toastState.show("Nuovo seed applicato", icon = LiquidIcons.Palette)
            },
            onDismissRequest = { colorDialogOpen = false },
            title = "Colore Seed Monet",
            confirmLabel = "Applica",
            cancelLabel = "Annulla",
            presets = demoPaletteOptions.map { it.color },
            backdrop = backdrop,
        )

        DemoAnimatedSection(order = 1) {
            LiquidInsetGroup(
                title = "Selettore Palette Monet",
                contentPadding = PaddingValues(16.dp),
            ) {
                LiquidPaletteSelector(
                    options = demoPaletteOptions,
                    selectedIndex = settings.selectedPaletteIndex,
                    onSelectIndex = { index ->
                        settings.selectPresetPalette(index)
                        toastState.show("Palette ${demoPaletteOptions[index].name}", icon = LiquidIcons.Palette)
                    },
                    backdrop = backdrop,
                )
        }
        }

        DemoAnimatedSection(order = 2) {
            LiquidInsetGroup {
                LiquidInsetRow(
                    title = "Apri Color Lab completo",
                    subtitle = "Spettro HSV interattivo e controllo fine dei canali",
                    icon = LiquidIcons.Palette,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    showDivider = false,
                    onClick = { onNavigate(DemoRoute.ColorLab) },
                )
        }
        }
    }

    LiquidDatePickerDialog(
        isOpen = dateDialogOpen,
        onDismissRequest = { dateDialogOpen = false },
        onDateSelected = { selectedDate = it },
        initialDate = selectedDate ?: today,
        backdrop = backdrop,
    )

    LiquidTimePickerDialog(
        isOpen = timeDialogOpen,
        onDismissRequest = { timeDialogOpen = false },
        onTimeSelected = { h, m ->
            selectedHour = h
            selectedMinute = m
        },
        initialHour = selectedHour,
        initialMinute = selectedMinute,
        backdrop = backdrop,
    )
}
