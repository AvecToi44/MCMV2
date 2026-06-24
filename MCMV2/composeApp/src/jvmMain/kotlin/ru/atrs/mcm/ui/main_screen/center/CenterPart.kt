package ru.atrs.mcm.ui.main_screen.center

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.DropdownMenu
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fazecast.jSerialComm.SerialPort
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowLeftCircle
import compose.icons.feathericons.ArrowRightCircle
import compose.icons.feathericons.Eye
import compose.icons.feathericons.Home
import compose.icons.feathericons.PauseCircle
import compose.icons.feathericons.PlayCircle
import compose.icons.feathericons.Sliders
import ru.atrs.mcm.enums.ExplorerMode
import ru.atrs.mcm.enums.StateParseBytes
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.atrs.mcm.enums.StateExperiments
import ru.atrs.mcm.launchPlay
import ru.atrs.mcm.serial_port.RouterCommunication
import ru.atrs.mcm.serial_port.RouterCommunication.comparatorToSolenoid
import ru.atrs.mcm.serial_port.RouterCommunication.reInitSolenoids
import ru.atrs.mcm.ui.custom.GaugeX
import ru.atrs.mcm.ui.main_screen.center.support_elements.SolenoidsPanel
import ru.atrs.mcm.ui.navigation.Screens
import ru.atrs.mcm.ui.screenNav
import ru.atrs.mcm.ui.styles.colorDarkForDashboardText
import ru.atrs.mcm.utils.BAUD_RATE
import ru.atrs.mcm.utils.COM_PORT
import ru.atrs.mcm.utils.EXPLORER_MODE
import ru.atrs.mcm.utils.GAUGES_IN_THE_ROW
import ru.atrs.mcm.utils.GLOBAL_STATE
import ru.atrs.mcm.utils.LAST_SCENARIO
import ru.atrs.mcm.utils.SHOW_BOTTOM_PANEL
import ru.atrs.mcm.utils.STATE_EXPERIMENT
import ru.atrs.mcm.utils.TWELVE_CHANNELS_MODE
import ru.atrs.mcm.utils.allowManipulationWithUI
import ru.atrs.mcm.utils.arrayOfComPorts
import ru.atrs.mcm.utils.dataGauges
import ru.atrs.mcm.utils.getComPorts_Array
import ru.atrs.mcm.utils.healthCheck
import ru.atrs.mcm.utils.indexOfScenario
import ru.atrs.mcm.utils.isExperimentStarts
import ru.atrs.mcm.utils.isOperatorPauseActive
import ru.atrs.mcm.utils.limitTime
import ru.atrs.mcm.utils.logError
import ru.atrs.mcm.utils.logGarbage
import ru.atrs.mcm.utils.operatorPauseDialogRequests
import ru.atrs.mcm.utils.pressures
import ru.atrs.mcm.utils.scenario
import ru.atrs.mcm.utils.test_time
import ru.atrs.mcm.utils.txtOfScenario


@Composable
fun CenterPiece(
) {
    var sizeRow    by remember {mutableStateOf(Size.Zero)}

//    var pressuresX by remember { mutableStateOf(FloatArray(8) { 0f }) }

    var pressure1X by remember { mutableStateOf(0f) }
    var pressure2X by remember { mutableStateOf(0f) }
    var pressure3X by remember { mutableStateOf(0f) }
    var pressure4X by remember { mutableStateOf(0f) }
    var pressure5X by remember { mutableStateOf(0f) }
    var pressure6X by remember { mutableStateOf(0f) }
    var pressure7X by remember { mutableStateOf(0f) }
    var pressure8X by remember { mutableStateOf(0f) }
    var pressure9X by remember  { mutableStateOf(0f) }
    var pressure10X by remember { mutableStateOf(0f) }
    var pressure11X by remember { mutableStateOf(0f) }
    var pressure12X by remember { mutableStateOf(0f) }
    val duration = MutableStateFlow(100L)

    val stateChart = remember { STATE_EXPERIMENT }
    val explMode = remember { EXPLORER_MODE }
    val expandedCom = remember { mutableStateOf(false) }
    val showBottomPanel = remember { mutableStateOf(SHOW_BOTTOM_PANEL) }
    var showAnalogPanel by remember { mutableStateOf(false) }
    var autoScenarioComment by remember { mutableStateOf("") }
    var operatorPauseDialogText by remember { mutableStateOf<String?>(null) }
    val allowManipulationWithUIInternal by remember { allowManipulationWithUI }

    val txt = remember { txtOfScenario }
    val uiScope = rememberCoroutineScope()

    val ctxScope =
        CoroutineScope(Dispatchers.IO) + rememberCoroutineScope().coroutineContext + CoroutineName("MainScreen-CenterPart")


    // Create element height in dp state
    var columnHeightDp by remember {
        mutableStateOf(0.dp)
    }
    var isPayloadComing = remember { mutableStateOf(false) }
    healthCheck()
//    LaunchedEffect(Unit) {
//        logGarbage("DisposableEffect STARTED")
//        jobFlowWriter.join()
//    }
//    // DisposableEffect: Add/remove listener
//    DisposableEffect(Unit) {
//        CoroutineScope(Dispatchers.IO).launch {
//            logGarbage("DisposableEffect ADD")
//
//        }
//
//        onDispose {
//            jobFlowWriter.cancel()
//            logGarbage("DisposableEffect OFF ${jobFlowWriter.isCompleted}  ${jobFlowWriter.isActive} ${jobFlowWriter.isCancelled}")
//        }
//    }
//    LaunchedEffect(STATE_EXPERIMENT.value) {
//        if (STATE_EXPERIMENT.value == StateExperiments.NONE) {
//            allowManipulationWithUI.value = true
//        }
//    }
    var counterAllowManipulationWithUI = 0
    LaunchedEffect(Unit) {
        while (true) {
            //logGarbage(">>> ${allowManipulationWithUI.value}  ${counterAllowManipulationWithUI}")
            if (allowManipulationWithUI.value == false && counterAllowManipulationWithUI >=5) {
                allowManipulationWithUI.value = true
            } else {
                counterAllowManipulationWithUI++
            }
            delay(1000)
        }
    }

    LaunchedEffect(true) {
        RouterCommunication.startReceiveFullData()
        RouterCommunication.comparatorToSolenoid(indexOfScenario.value)
        RouterCommunication.sendScenarioToController()
        RouterCommunication.sendFrequency()
    }



    LaunchedEffect(true) {
        println("12 mode: ${TWELVE_CHANNELS_MODE.toString()}")
        dataGauges.collect {
           // logGarbage("${it.toString()}<<<")
            isPayloadComing.value = true
            pressure1X = it.pressure1
            pressure2X = it.pressure2
            pressure3X = it.pressure3
            pressure4X = it.pressure4
            pressure5X = it.pressure5
            pressure6X = it.pressure6
            pressure7X = it.pressure7
            pressure8X = it.pressure8
            pressure9X = it.pressure9
            pressure10X = it.pressure10
            pressure11X = it.pressure11
            pressure12X = it.pressure12
        }
    }

    LaunchedEffect(Unit) {
        operatorPauseDialogRequests.collect { message ->
            operatorPauseDialogText = message
        }
    }

    LaunchedEffect(explMode.value, stateChart.value, scenario.size) {
        autoScenarioComment = ""

        if (explMode.value != ExplorerMode.AUTO) {
            return@LaunchedEffect
        }
        if (stateChart.value != StateExperiments.RECORDING) {
            return@LaunchedEffect
        }
        if (scenario.isEmpty()) {
            return@LaunchedEffect
        }

        val startTime = System.currentTimeMillis()
        var totalPauseDuration = 0L
        var pauseStartTime = 0L
        val totalTime = scenario.sumOf { it.time.coerceAtLeast(0).toLong() }

        while (true) {
            if (explMode.value != ExplorerMode.AUTO || stateChart.value != StateExperiments.RECORDING) {
                break
            }

            if (isOperatorPauseActive.value) {
                if (pauseStartTime == 0L) {
                    pauseStartTime = System.currentTimeMillis()
                }
                delay(100)
                continue
            }

            if (pauseStartTime != 0L) {
                totalPauseDuration += System.currentTimeMillis() - pauseStartTime
                pauseStartTime = 0L
            }

            val elapsed = System.currentTimeMillis() - startTime - totalPauseDuration

            if (elapsed >= totalTime) {
                autoScenarioComment = ""
                break
            }

            var accumulated = 0L
            var stepIdx = 0
            for (i in scenario.indices) {
                val t = scenario[i].time.coerceAtLeast(0).toLong()
                if (elapsed < accumulated + t) {
                    stepIdx = i
                    break
                }
                accumulated += t
            }

            autoScenarioComment = scenario[stepIdx].comment
            delay(100)
        }

        if (explMode.value == ExplorerMode.AUTO && stateChart.value == StateExperiments.RECORDING) {
            autoScenarioComment = ""
        }
    }

    /**
     * Composer:
     */
    Column(
        modifier = Modifier //.padding(10.dp)
            .fillMaxSize()
            .background(Color.Black)
            .onGloballyPositioned { coordinates ->
                sizeRow = coordinates.size.toSize()
            }
    ) {
        Row(Modifier.weight(5f)) {

            LazyVerticalGrid(
                modifier = Modifier.fillMaxSize().onGloballyPositioned { coordinates ->
                    // Set column height using the LayoutCoordinates
                    if (coordinates.size.width != 0) {
                        columnHeightDp = (coordinates.size.width / GAUGES_IN_THE_ROW).dp
                    }
                },
                //columns = GridCells.Adaptive(150.dp),
                columns = GridCells.Fixed(GAUGES_IN_THE_ROW),
                verticalArrangement =   Arrangement.Center,
                horizontalArrangement = Arrangement.Center,
                // content padding
                contentPadding = PaddingValues(
                    start = 0.dp,
                    top = 0.dp,
                    end = 0.dp,
                    bottom = 0.dp
                ),
                content = {
                    if (pressures.getOrNull(0)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(0)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure1X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    if (pressures.getOrNull(1)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(1)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure2X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }

                        }
                    }

                    if (pressures.getOrNull(2)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(2)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure3X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }

                    if (pressures.getOrNull(3)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(3)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure4X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }

                    if (pressures.getOrNull(4)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(4)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure5X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }

                    if (pressures.getOrNull(5)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(5)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure6X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }

                    if (pressures.getOrNull(6)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(6)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure7X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }

                    if (pressures.getOrNull(7)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(7)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure8X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    if (pressures.getOrNull(8)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(8)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure9X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    if (pressures.getOrNull(9)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(9)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure10X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    if (pressures.getOrNull(10)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(10)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure11X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    if (pressures.getOrNull(11)?.isVisible == true) {
                        item {
                            Box(Modifier.aspectRatio(1f)) {
                                pressures.getOrNull(11)?.let {
                                    GaugeX(
                                        DpSize(columnHeightDp, columnHeightDp),
                                        pressure12X,
                                        (it.minValue),
                                        (it.maxValue),
                                        unit = (it).unit ?: "no defined",
                                        displayName = it.displayName,
                                        comment =     it.commentString
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Box(Modifier.aspectRatio(1f)) {
                            Text("${LAST_SCENARIO.value} \n\n (Step #${indexOfScenario.value}) Analog1:${scenario.getOrNull(indexOfScenario.value)?.analog1} Analog2:${scenario.getOrNull(indexOfScenario.value)?.analog2}}", color = colorDarkForDashboardText)
                        }
                    }
                    //item { Box(Modifier.size(50.dp).background(Color.Red)) { Text(modifier = Modifier.align(Alignment.Center),textAlign = TextAlign.Center, text = "Pressure NOT Defined") } }
                }
            )
        }
        if (showBottomPanel.value) {
            Row(Modifier.fillMaxSize().weight(1.3f), horizontalArrangement = Arrangement.SpaceAround) {
                Column(
                    Modifier
                        .width(200.dp)
                        .fillMaxHeight()
                        .border(width = 2.dp, color = Color.DarkGray, shape = RoundedCornerShape(8.dp))
                        .background(color = Color.DarkGray, shape = RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.padding(3.dp).fillMaxWidth().border(width = 2.dp, color = Color.Gray, shape = RoundedCornerShape(8.dp)).padding(10.dp)) {
                        Text(
                            if (explMode.value == ExplorerMode.AUTO) {
                                autoScenarioComment.takeIf { it.isNotBlank() } ?: "${STATE_EXPERIMENT.value.name}"
                            } else {
                                "${txt.value}"
                            },
                            fontWeight = FontWeight.Bold
                        )
                        Text( "${COM_PORT},${BAUD_RATE},${limitTime}ms" , fontSize = 12.sp)
                    }

                    Row(Modifier.fillMaxWidth().padding(5.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Box(
                            Modifier
                                .width(80.dp)
                                .height(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable {
                                    if (allowManipulationWithUIInternal) {
                                        ctxScope.launch {
                                            if (explMode.value == ExplorerMode.AUTO) {
                                                launchPlay()
                                            } else if (explMode.value == ExplorerMode.MANUAL) {
                                                indexOfScenario.value--
                                                comparatorToSolenoid(indexOfScenario.value)
                                                scenario.getOrNull(indexOfScenario.value)
                                                    ?.let { txtOfScenario.value = it.comment }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = if (explMode.value == ExplorerMode.AUTO) FeatherIcons.PlayCircle else FeatherIcons.ArrowLeftCircle,
                                contentDescription = "Play",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        ///////////////////
                        Box(
                            Modifier
                                .width(80.dp)
                                .height(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable {
                                    if (allowManipulationWithUIInternal) {
                                        ctxScope.launch {
                                            if (explMode.value == ExplorerMode.AUTO) {
                                                reInitSolenoids()
                                                GLOBAL_STATE.value = StateParseBytes.WAIT
                                            } else if (explMode.value == ExplorerMode.MANUAL) {
                                                indexOfScenario.value++
                                                comparatorToSolenoid(indexOfScenario.value)
                                                scenario.getOrNull(indexOfScenario.value)
                                                    ?.let { txtOfScenario.value = it.comment }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = if (explMode.value == ExplorerMode.AUTO) FeatherIcons.PauseCircle else FeatherIcons.ArrowRightCircle,
                                contentDescription = "Pause",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth().padding(1.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable {
                                    if (allowManipulationWithUIInternal) {
                                        CoroutineScope(Dispatchers.IO + CoroutineName("onCloseRequest")).launch {
                                            delay(10)
                                            RouterCommunication.stopSerialCommunication()
                                            scenario.clear()
                                        }
                                        screenNav.value = Screens.STARTER
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = FeatherIcons.Home,
                                contentDescription = "Home",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        /////////////
                        Box(
                            Modifier
                                .size(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable { expandedCom.value = !expandedCom.value },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = FeatherIcons.Sliders,
                                contentDescription = "Show and Hide",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(24.dp)
                            )
                            DropdownMenu(
                                modifier = Modifier.background(Color.White),
                                expanded = expandedCom.value,
                                onDismissRequest = { expandedCom.value = false },
                            ) {
                                Text(
                                    "AUTO", fontSize = 18.sp, modifier = Modifier.fillMaxSize().padding(10.dp)
                                        .clickable(onClick = {
                                            EXPLORER_MODE.value = ExplorerMode.AUTO
                                            expandedCom.value = false
                                        }), color = Color.Black
                                )
                                Text(
                                    "MANUAL", fontSize = 18.sp, modifier = Modifier.fillMaxSize().padding(10.dp)
                                        .clickable(onClick = {
                                            EXPLORER_MODE.value = ExplorerMode.MANUAL
                                            expandedCom.value = false
                                        }), color = Color.Black
                                )
                            }
                        }
                        /////////////////
                        Box(
                            Modifier
                                .size(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable {
                                    showBottomPanel.value = !showBottomPanel.value
                                    SHOW_BOTTOM_PANEL = showBottomPanel.value
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                imageVector = FeatherIcons.Eye,
                                contentDescription = "Show and Hide",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Box(
                            Modifier
                                .size(40.dp)
                                .border(2.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                .background(Color(0xFF444444), RoundedCornerShape(4.dp))
                                .clickable {
                                    showAnalogPanel = !showAnalogPanel
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "AN",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                /**
                 * SOLENOIDS PANEL
                 */
                SolenoidsPanel(sizeRow = sizeRow, duration = duration, showAnalogPanel = showAnalogPanel)
            }
        } else {
            Row(Modifier.fillMaxSize().background(Color.DarkGray).weight(0.2f), horizontalArrangement = Arrangement.SpaceAround) {
                if (isExperimentStarts) {
                    Text(
                        "Rec...",
                        modifier = Modifier.padding(top = (10).dp, start = 20.dp).clickable {
                        },
                        fontFamily = FontFamily.Default,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                }

                AnimatedVisibility(isPayloadComing.value) {
                    Box(Modifier.clickable {
                        if (allowManipulationWithUIInternal) {
                            test_time = 0
                            // launch
                            if (explMode.value == ExplorerMode.AUTO) {
                                launchPlay()
                            } else if (explMode.value == ExplorerMode.MANUAL) {
                                indexOfScenario.value--
                                ctxScope.launch { comparatorToSolenoid(indexOfScenario.value) }
                                scenario.getOrNull(indexOfScenario.value)?.let { txtOfScenario.value = it.comment }
                                //txtOfScenario.value = scenario.getOrNull(indexOfScenario.value)?.text
                                //txtOfScenario.value = scenario[indexOfScenario.value].text
                            }
                        }

                    }) {
                        Text(
                            if (explMode.value == ExplorerMode.AUTO) "▶" else "⏪",
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = (10).dp, start = 20.dp),
                            fontFamily = FontFamily.Default,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Box(Modifier.clickable {
                    //stop scenario
                    if (allowManipulationWithUIInternal) {
                        CoroutineScope(Dispatchers.IO).launch {
                            if (explMode.value == ExplorerMode.AUTO) {
                                reInitSolenoids()
                                GLOBAL_STATE.value = StateParseBytes.WAIT
//                            initSerialCommunication()
//                            startReceiveFullData()
                            } else if (explMode.value == ExplorerMode.MANUAL) {
                                indexOfScenario.value++
                                comparatorToSolenoid(indexOfScenario.value)

                                //txtOfScenario.value = scenario.getOrElse(indexOfScenario.value) { 0 }
                                scenario.getOrNull(indexOfScenario.value)?.let { txtOfScenario.value = it.comment }
                                //txtOfScenario.value = scenario.getOrElse(indexOfScenario.value) { scenario[0] }.text
                            }
                        }
                    }

                }) {
                    Text(
                        if (explMode.value == ExplorerMode.AUTO) "⏸" else "⏩",
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = (10).dp, start = 20.dp),
                        fontFamily = FontFamily.Default,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(Modifier.clickable {
                    if (allowManipulationWithUIInternal) {
                        CoroutineScope(Dispatchers.IO+CoroutineName("onCloseRequest")).launch {
                            delay(10)
                            RouterCommunication.stopSerialCommunication()
                            scenario.clear()
                        }
                        screenNav.value = Screens.STARTER
                    } else {
                        logError("dont allowManipulationWithUI in CenterPart")
                    }

                }) {
                    Text(
                        "Home↩️",
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = (10).dp, start = 20.dp),
                        fontFamily = FontFamily.Default,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Box(Modifier.clickable {
                    showBottomPanel.value = !showBottomPanel.value
                    SHOW_BOTTOM_PANEL = showBottomPanel.value
                }) {
                    Text(
                        "Open Currents⚡️",
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = (10).dp, start = 20.dp),
                        fontFamily = FontFamily.Default,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        operatorPauseDialogText?.let { pauseMessage ->
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                    usePlatformDefaultWidth = false,
                )
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .fillMaxHeight(0.75f),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF5F7FA),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Text(
                            text = "Commands for operator",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                        )

                        Text(
                            text = pauseMessage,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            fontSize = 60.sp,
                            lineHeight = 68.sp,
                            color = Color(0xFF111827),
                        )

                        Button(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            onClick = {
                                uiScope.launch {
                                    withContext(Dispatchers.IO) {
                                        RouterCommunication.resumeAfterPause()
                                    }
                                    isOperatorPauseActive.value = false
                                    operatorPauseDialogText = null
                                }
                            }
                        ) {
                            Text("OK", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

