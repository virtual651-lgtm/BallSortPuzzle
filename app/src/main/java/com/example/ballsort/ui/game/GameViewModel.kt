/*
 * com.example.ballsort.ui.game
 * Oyun ViewModel'i: Royal Pacing, Saray Hükümdarları, Ekonomi (Altın/Jeton),
 * Geri Alma kısıtı, Wi-Fi kesintisiz rövanş ve Bot/Boss düellolarını yönetir.
 */
package com.example.ballsort.ui.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ballsort.data.InProgress
import com.example.ballsort.data.LevelResult
import com.example.ballsort.data.MoveDto
import com.example.ballsort.data.ProgressRepository
import com.example.ballsort.data.Settings
import com.example.ballsort.data.SettingsRepository
import com.example.ballsort.di.DefaultDispatcher
import com.example.ballsort.domain.DifficultyCurve
import com.example.ballsort.domain.GameEconomy
import com.example.ballsort.domain.GameLogic
import com.example.ballsort.domain.LevelGenerator
import com.example.ballsort.domain.Solver
import com.example.ballsort.domain.StarCalculator
import com.example.ballsort.domain.model.BotDifficulty
import com.example.ballsort.domain.model.GameStatus
import com.example.ballsort.domain.model.LevelConfig
import com.example.ballsort.domain.model.LevelTier
import com.example.ballsort.domain.model.Move
import com.example.ballsort.domain.model.PalaceTheme
import com.example.ballsort.domain.model.Tube
import com.example.ballsort.platform.LanDuelState
import com.example.ballsort.platform.LanDuelTransport
import com.example.ballsort.util.currentEpochDay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val lanDuelTransport: LanDuelTransport,
    @DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val initialLevelId: Int = checkNotNull(savedStateHandle["levelId"])

    private val _uiState = MutableStateFlow(GameUiState(levelId = initialLevelId))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<GameEffect>(extraBufferCapacity = 16)
    val effects: SharedFlow<GameEffect> = _effects.asSharedFlow()

    private val history = mutableListOf<Move>()
    private var hintsUsed: Int = 0
    private var extraTubeUsed: Boolean = false
    private var freeUndos: Int = GameEconomy.FREE_UNDOS_PER_LEVEL
    private var transferSeq = 0L
    private var shakeSeq = 0L
    private var timerJob: Job? = null
    private var botJob: Job? = null
    private var isScreenActive = true
    private var currentSettings = Settings()
    private var pendingEndStatus: GameStatus? = null
    private var currentConfig: LevelConfig = configForRoute(initialLevelId)
    private var currentLanSeed: Long? = null

    init {
        observeSettings()
        observeProgress()
        observeLanDuel()
        loadLevel(initialLevelId, forceFresh = false)
    }

    private fun observeProgress() {
        viewModelScope.launch {
            progressRepository.saveData.collect { save ->
                _uiState.update {
                    it.copy(
                        coins = save.coins,
                        extraTubeTokens = save.extraTubeTokens,
                        undoTokens = save.undoTokens,
                        swapTokens = save.swapTokens,
                        extraTubeAvailable = !extraTubeUsed && (save.extraTubeTokens > 0 || save.coins >= GameEconomy.EXTRA_TUBE_COST),
                    )
                }
            }
        }
    }

    private fun observeLanDuel() {
        viewModelScope.launch {
            lanDuelTransport.state.collect { lan ->
                if (!_uiState.value.isLanDuel) return@collect
                if (lan is LanDuelState.InMatch) {
                    if (currentLanSeed != null && lan.seed != currentLanSeed) {
                        // Yeni rövanş tohumu geldi -> yeni maça sıfırdan başla
                        currentLanSeed = lan.seed
                        loadLevel(-3, forceFresh = true)
                        return@collect
                    }
                    currentLanSeed = lan.seed

                    if (lan.opponentWon && _uiState.value.status == GameStatus.Playing) {
                        timerJob?.cancel()
                        _uiState.update {
                            it.copy(
                                lanOpponentCompleted = lan.opponentCompleted,
                                lanOpponentTotal = lan.opponentTotal,
                                lanOpponentMoves = lan.opponentMoves,
                                duelBotWon = true,
                                status = GameStatus.Stuck,
                                lanMyWins = lan.myWins,
                                lanOpponentWins = lan.opponentWins,
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                lanOpponentCompleted = lan.opponentCompleted,
                                lanOpponentTotal = lan.opponentTotal,
                                lanOpponentMoves = lan.opponentMoves,
                                rematchRequestedByOpponent = lan.rematchRequestedByOpponent,
                                rematchRequestedByMe = lan.rematchRequestedByMe,
                                lanMyWins = lan.myWins,
                                lanOpponentWins = lan.opponentWins,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                currentSettings = settings
                _uiState.update {
                    it.copy(
                        colorBlind = settings.colorBlind,
                        ballSkin = settings.ballSkin,
                        tubeSkin = settings.tubeSkin,
                    )
                }
            }
        }
    }

    private fun configForRoute(levelId: Int): LevelConfig = when {
        levelId == -1 -> DifficultyCurve.dailyConfig(currentEpochDay())
        BotDifficulty.isBotDuel(levelId) -> DifficultyCurve.duelConfig(difficulty = BotDifficulty.fromLevelId(levelId))
        levelId == -3 -> DifficultyCurve.duelConfig(
            (lanDuelTransport.state.value as? LanDuelState.InMatch)?.seed ?: System.currentTimeMillis()
        )
        else -> DifficultyCurve.configFor(levelId)
    }

    private fun loadLevel(levelId: Int, forceFresh: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            botJob?.cancel()
            val isDaily = levelId == -1
            val isCustomBotDuel = BotDifficulty.isBotDuel(levelId)
            val isLanDuel = levelId == -3
            val pacing = if (levelId > 0) PalaceTheme.getPacing(levelId) else PalaceTheme.getPacing(1)

            // Boss Seviyelerinde (% 10 == 0) görsel tema, unvan ve sandık ödülleri aktiftir.
            // Zaman baskısı ve bot yarışı kaldırılmıştır; oyuncu istediği kadar düşünerek oynayabilir.
            val isBossLevel = levelId > 0 && pacing.tier == LevelTier.BOSS
            val isDuel = isCustomBotDuel
            val botDifficulty = if (isCustomBotDuel) BotDifficulty.fromLevelId(levelId) else null

            val epochDay = if (isDaily) currentEpochDay() else null
            currentConfig = when {
                isDaily -> DifficultyCurve.dailyConfig(epochDay!!)
                isCustomBotDuel -> DifficultyCurve.duelConfig(difficulty = botDifficulty ?: BotDifficulty.MEDIUM)
                isLanDuel -> {
                    val lanMatch = lanDuelTransport.state.value as? LanDuelState.InMatch
                    DifficultyCurve.duelConfig(
                        seed = lanMatch?.seed ?: System.currentTimeMillis(),
                        difficulty = lanMatch?.difficulty ?: BotDifficulty.MEDIUM,
                    )
                }
                else -> DifficultyCurve.configFor(levelId)
            }

            val save = progressRepository.saveData.first()
            val saved = if (isDuel || isLanDuel) null else save.inProgress
            val canResume = !forceFresh && !isDuel && !isLanDuel && saved != null && (
                (isDaily && saved.dailyEpochDay == epochDay) ||
                    (!isDaily && saved.levelId == levelId && saved.dailyEpochDay == null)
                )

            history.clear()
            pendingEndStatus = null

            if (canResume) {
                val nonNullSaved = saved ?: return@launch
                history.addAll(nonNullSaved.history.map { Move(it.from, it.to, it.count) })
                hintsUsed = nonNullSaved.hintsUsed
                extraTubeUsed = nonNullSaved.extraTubeUsed
                freeUndos = nonNullSaved.freeUndosRemaining

                val maxMoves = nonNullSaved.maxMoves ?: currentConfig.maxMoves
                val restoredMasks = if (nonNullSaved.mysteryMasks.size == nonNullSaved.tubes.size) {
                    revealTopBalls(nonNullSaved.mysteryMasks)
                } else {
                    emptyMysteryMasks(nonNullSaved.tubes)
                }
                val moveLimitReached = maxMoves != null && nonNullSaved.moves >= maxMoves
                val resumedStatus = when {
                    GameLogic.isSolved(nonNullSaved.tubes, currentConfig.capacity) -> GameStatus.Won
                    moveLimitReached || GameLogic.isStuck(nonNullSaved.tubes, currentConfig.capacity) -> GameStatus.Stuck
                    else -> GameStatus.Playing
                }
                _uiState.value = GameUiState(
                    levelId = levelId,
                    isDaily = isDaily,
                    capacity = currentConfig.capacity,
                    tubes = nonNullSaved.tubes,
                    selectedTube = null,
                    moves = nonNullSaved.moves,
                    maxMoves = maxMoves,
                    elapsedMs = saved.elapsedMs,
                    canUndo = history.isNotEmpty(),
                    freeUndosRemaining = freeUndos,
                    coins = save.coins,
                    extraTubeTokens = save.extraTubeTokens,
                    undoTokens = save.undoTokens,
                    swapTokens = save.swapTokens,
                    extraTubeAvailable = !extraTubeUsed && (save.extraTubeTokens > 0 || save.coins >= GameEconomy.EXTRA_TUBE_COST),
                    status = resumedStatus,
                    isLoading = false,
                    colorBlind = currentSettings.colorBlind,
                    ballSkin = currentSettings.ballSkin,
                    tubeSkin = currentSettings.tubeSkin,
                    mysteryMasks = restoredMasks,
                    hasMoveLimit = maxMoves != null,
                    pacing = pacing,
                )
            } else {
                val tubes = withContext(defaultDispatcher) {
                    LevelGenerator.generate(currentConfig)
                }
                val optimalForLimits = if (isDuel || currentConfig.hasMoveLimit) {
                    Solver.solve(
                        tubes = tubes,
                        capacity = currentConfig.capacity,
                        multiMove = true,
                        timeoutMs = 1_500L,
                        dispatcher = defaultDispatcher,
                    )?.size ?: StarCalculator.fallbackOptimalMoves(
                        colorCount = currentConfig.colorCount,
                        capacity = currentConfig.capacity,
                    )
                } else {
                    0
                }
                val botTotal = if (isDuel) {
                    val mult = botDifficulty?.moveMultiplier ?: 1.0f
                    (optimalForLimits * mult).toInt().coerceAtLeast(optimalForLimits)
                } else {
                    0
                }
                val computedMaxMoves = when {
                    currentConfig.maxMoves != null -> currentConfig.maxMoves
                    currentConfig.hasMoveLimit && !isDuel && !isLanDuel ->
                        (optimalForLimits * 1.65f).toInt().coerceAtLeast(optimalForLimits + 6)
                    else -> null
                }
                val initialMasks = if (!isDuel && !isLanDuel && currentConfig.mysteryCount > 0) {
                    buildMysteryMasks(tubes, currentConfig.mysteryCount, currentConfig.seed)
                } else {
                    emptyMysteryMasks(tubes)
                }
                hintsUsed = 0
                extraTubeUsed = false
                freeUndos = GameEconomy.FREE_UNDOS_PER_LEVEL

                _uiState.value = GameUiState(
                    levelId = levelId,
                    isDaily = isDaily,
                    isDuel = isDuel,
                    isLanDuel = isLanDuel,
                    botDifficulty = botDifficulty,
                    botMoves = 0,
                    botTotalMoves = botTotal,
                    lanOpponentTotal = currentConfig.colorCount,
                    duelBotWon = false,
                    capacity = currentConfig.capacity,
                    tubes = tubes,
                    selectedTube = null,
                    moves = 0,
                    maxMoves = computedMaxMoves,
                    elapsedMs = 0L,
                    canUndo = false,
                    freeUndosRemaining = freeUndos,
                    coins = save.coins,
                    extraTubeTokens = save.extraTubeTokens,
                    undoTokens = save.undoTokens,
                    swapTokens = save.swapTokens,
                    extraTubeAvailable = save.extraTubeTokens > 0 || save.coins >= GameEconomy.EXTRA_TUBE_COST,
                    status = GameStatus.Playing,
                    isLoading = false,
                    colorBlind = currentSettings.colorBlind,
                    ballSkin = currentSettings.ballSkin,
                    tubeSkin = currentSettings.tubeSkin,
                    mysteryMasks = initialMasks,
                    hasMoveLimit = computedMaxMoves != null,
                    pacing = pacing,
                )
                persistInProgress()
            }
            startTimerIfNeeded()
            startBotDuelIfNeeded()
        }
    }

    fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.TubeTapped -> handleTubeTap(event.index)
            GameEvent.Undo -> handleUndo()
            GameEvent.Restart -> handleRestart()
            GameEvent.AddTube -> handleAddTube()
            GameEvent.RequestHint -> handleHint()
            GameEvent.ToggleSwapMode -> handleToggleSwapMode()
            GameEvent.NextLevel -> handleNextLevel()
            GameEvent.AnimationFinished -> handleAnimationFinished()
            GameEvent.RequestRematch -> lanDuelTransport.requestRematch()
            GameEvent.ScreenResumed -> {
                isScreenActive = true
                startTimerIfNeeded()
                startBotDuelIfNeeded()
            }
            GameEvent.ScreenPaused -> {
                isScreenActive = false
                timerJob?.cancel()
                botJob?.cancel()
                viewModelScope.launch { persistInProgress() }
            }
        }
    }

    private fun handleTubeTap(index: Int) {
        val state = _uiState.value
        if (state.isLoading || state.isAnimating || state.status != GameStatus.Playing) return
        if (index !in state.tubes.indices) return

        if (state.isSwapMode) {
            handleSwapTap(index)
            return
        }

        val selected = state.selectedTube
        if (selected == null) {
            if (state.tubes[index].isNotEmpty()) {
                _uiState.update { it.copy(selectedTube = index, hintMove = null) }
                _effects.tryEmit(GameEffect.SelectTube)
            }
            return
        }

        if (selected == index) {
            _uiState.update { it.copy(selectedTube = null) }
            return
        }

        val movedColor = state.tubes[selected].lastOrNull() ?: return
        val targetSlotBefore = state.tubes[index].size
        val result = GameLogic.applyMove(
            tubes = state.tubes,
            from = selected,
            to = index,
            capacity = state.capacity,
            multiMove = currentSettings.multiMove,
        )

        if (result == null) {
            shakeSeq++
            _uiState.update {
                it.copy(
                    selectedTube = null,
                    invalidShakeTube = index,
                    invalidShakeToken = shakeSeq,
                )
            }
            _effects.tryEmit(GameEffect.InvalidMove)
            return
        }

        val (nextTubes, move) = result
        val nextMasks = applyMoveToMysteryMasks(state.mysteryMasks, move, nextTubes)
        history.add(move)
        val nextMoves = state.moves + 1
        val completedTube = GameLogic.isTubeCompleted(nextTubes[index], state.capacity)
        val won = GameLogic.isSolved(nextTubes, state.capacity)
        val moveLimitReached = state.maxMoves != null && nextMoves >= state.maxMoves
        val stuck = !won && (moveLimitReached || GameLogic.isStuck(nextTubes, state.capacity))

        pendingEndStatus = when {
            won -> GameStatus.Won
            stuck -> GameStatus.Stuck
            else -> null
        }

        transferSeq++
        _uiState.update {
            it.copy(
                tubes = nextTubes,
                mysteryMasks = nextMasks,
                selectedTube = null,
                moves = nextMoves,
                canUndo = true,
                hintMove = null,
                isAnimating = true,
                activeTransfer = TransferAnimation(
                    id = transferSeq,
                    from = move.from,
                    to = move.to,
                    colorId = movedColor,
                    count = move.count,
                    targetStartSlot = targetSlotBefore,
                ),
            )
        }

        if (completedTube && !won) {
            _effects.tryEmit(GameEffect.TubeCompleted)
        } else {
            _effects.tryEmit(GameEffect.BallPlaced)
        }

        if (state.isLanDuel) {
            val completedCount = nextTubes.count { GameLogic.isTubeCompleted(it, state.capacity) }
            lanDuelTransport.sendProgress(
                completedTubes = completedCount,
                totalColors = currentConfig.colorCount,
                moves = nextMoves,
                won = won,
            )
        }

        viewModelScope.launch {
            persistInProgress()
        }
    }

    private fun handleAnimationFinished() {
        val state = _uiState.value
        if (!state.isAnimating && state.activeTransfer == null && state.activeSwapTransfer == null) return

        val endStatus = pendingEndStatus
        pendingEndStatus = null

        if (endStatus == GameStatus.Won) {
            timerJob?.cancel()
            botJob?.cancel()
            _uiState.update {
                it.copy(
                    isAnimating = false,
                    activeTransfer = null,
                    activeSwapTransfer = null,
                    status = GameStatus.Won,
                )
            }
            _effects.tryEmit(GameEffect.LevelWon)
            finalizeWin(state.tubes, state.moves, state.elapsedMs)
        } else if (endStatus == GameStatus.Stuck) {
            timerJob?.cancel()
            _uiState.update {
                it.copy(
                    isAnimating = false,
                    activeTransfer = null,
                    activeSwapTransfer = null,
                    status = GameStatus.Stuck,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isAnimating = false,
                    activeTransfer = null,
                    activeSwapTransfer = null,
                )
            }
        }
    }

    private fun handleToggleSwapMode() {
        val state = _uiState.value
        if (state.isLoading || state.isAnimating || state.status != GameStatus.Playing) return

        if (!state.isSwapMode) {
            val canSwap = state.swapTokens > 0 || state.coins >= GameEconomy.SWAP_COST
            if (!canSwap) {
                shakeSeq++
                _uiState.update {
                    it.copy(invalidShakeToken = shakeSeq)
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return
            }
            _uiState.update {
                it.copy(
                    isSwapMode = true,
                    swapFirstSelectedTube = null,
                    selectedTube = null,
                    hintMove = null,
                )
            }
            _effects.tryEmit(GameEffect.SelectTube)
        } else {
            _uiState.update {
                it.copy(
                    isSwapMode = false,
                    swapFirstSelectedTube = null,
                )
            }
        }
    }

    private fun handleSwapTap(index: Int) {
        val state = _uiState.value
        val firstSelected = state.swapFirstSelectedTube
        if (firstSelected == null) {
            if (state.tubes[index].isEmpty()) {
                shakeSeq++
                _uiState.update {
                    it.copy(
                        invalidShakeTube = index,
                        invalidShakeToken = shakeSeq,
                    )
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return
            }
            _uiState.update { it.copy(swapFirstSelectedTube = index) }
            _effects.tryEmit(GameEffect.SelectTube)
            return
        }

        if (firstSelected == index) {
            _uiState.update { it.copy(swapFirstSelectedTube = null) }
            return
        }

        if (state.tubes[index].isEmpty()) {
            shakeSeq++
            _uiState.update {
                it.copy(
                    invalidShakeTube = index,
                    invalidShakeToken = shakeSeq,
                )
            }
            _effects.tryEmit(GameEffect.InvalidMove)
            return
        }

        val tubeA = firstSelected
        val tubeB = index
        val ballsA = state.tubes[tubeA]
        val ballsB = state.tubes[tubeB]
        val ballA = ballsA.last()
        val ballB = ballsB.last()

        viewModelScope.launch {
            val paid = if (state.swapTokens > 0) {
                progressRepository.useSwapToken()
            } else if (state.coins >= GameEconomy.SWAP_COST) {
                progressRepository.spendCoins(GameEconomy.SWAP_COST)
            } else {
                false
            }

            if (!paid) {
                shakeSeq++
                _uiState.update {
                    it.copy(
                        isSwapMode = false,
                        swapFirstSelectedTube = null,
                        invalidShakeTube = index,
                        invalidShakeToken = shakeSeq,
                    )
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return@launch
            }

            val newTubeA = ballsA.dropLast(1) + ballB
            val newTubeB = ballsB.dropLast(1) + ballA
            val nextTubes = state.tubes.toMutableList().apply {
                this[tubeA] = newTubeA
                this[tubeB] = newTubeB
            }

            val nextMoves = state.moves + 1
            val won = GameLogic.isSolved(nextTubes, state.capacity)
            val moveLimitReached = state.maxMoves != null && nextMoves >= state.maxMoves
            val stuck = !won && (moveLimitReached || GameLogic.isStuck(nextTubes, state.capacity))

            pendingEndStatus = when {
                won -> GameStatus.Won
                stuck -> GameStatus.Stuck
                else -> null
            }

            transferSeq++
            _uiState.update {
                it.copy(
                    tubes = nextTubes,
                    moves = nextMoves,
                    isSwapMode = false,
                    swapFirstSelectedTube = null,
                    isAnimating = true,
                    activeSwapTransfer = SwapAnimation(
                        id = transferSeq,
                        tubeA = tubeA,
                        tubeB = tubeB,
                        colorA = ballA,
                        colorB = ballB,
                        targetSlotA = newTubeA.size - 1,
                        targetSlotB = newTubeB.size - 1,
                    ),
                )
            }
            _effects.tryEmit(GameEffect.SwapCompleted)
            persistInProgress()
        }
    }

    private fun finalizeWin(tubes: List<Tube>, moves: Int, elapsedMs: Long) {
        viewModelScope.launch {
            val initialTubes = withContext(defaultDispatcher) {
                LevelGenerator.generate(currentConfig)
            }
            val optimal = Solver.solve(
                tubes = initialTubes,
                capacity = currentConfig.capacity,
                multiMove = currentSettings.multiMove,
                timeoutMs = 1_000L,
                dispatcher = defaultDispatcher,
            )?.size ?: StarCalculator.fallbackOptimalMoves(
                colorCount = currentConfig.colorCount,
                capacity = currentConfig.capacity,
            )

            val stars = StarCalculator.calcStars(
                moves = moves,
                optimalMoves = optimal,
                hintsUsed = hintsUsed,
            )

            val pacing = _uiState.value.pacing
            val baseReward = when (stars) {
                3 -> 30
                2 -> 20
                else -> 10
            }
            val earnedCoins = baseReward * pacing.coinMultiplier
            val isBoss = pacing.tier == LevelTier.BOSS

            _uiState.update {
                it.copy(
                    stars = stars,
                    earnedCoins = earnedCoins,
                    isChestOpened = isBoss,
                )
            }

            if (isBoss) {
                _effects.tryEmit(GameEffect.ChestOpened)
            }

            if (_uiState.value.isLanDuel) {
                lanDuelTransport.recordMatchOutcome(iWon = true)
                progressRepository.recordDuelWin()
                return@launch
            }
            if (_uiState.value.isDuel) {
                progressRepository.recordDuelWin()
                return@launch
            }
            if (hintsUsed == 0) {
                progressRepository.recordNoHintWin()
            }
            if (_uiState.value.isDaily) {
                progressRepository.saveDailyCompleted(currentEpochDay())
            } else {
                progressRepository.saveResult(
                    levelId = currentConfig.levelId,
                    result = LevelResult(
                        stars = stars,
                        bestMoves = moves,
                        bestTimeMs = elapsedMs,
                    ),
                )
            }
        }
    }

    private fun handleUndo() {
        val state = _uiState.value
        if (state.isAnimating || state.isLoading || history.isEmpty()) return
        if (state.status == GameStatus.Won) return

        // Geri Alma Taktiksel Kısıtlama Mekanizması
        viewModelScope.launch {
            val canProceed = when {
                freeUndos > 0 -> {
                    freeUndos--
                    true
                }
                state.undoTokens > 0 -> {
                    progressRepository.useUndoToken()
                }
                state.coins >= GameEconomy.UNDO_COST -> {
                    progressRepository.spendCoins(GameEconomy.UNDO_COST)
                }
                else -> false
            }

            if (!canProceed) {
                // Yetersiz altın / hak -> salla
                shakeSeq++
                _uiState.update {
                    it.copy(
                        invalidShakeTube = 0,
                        invalidShakeToken = shakeSeq,
                    )
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return@launch
            }

            val lastMove = history.removeAt(history.lastIndex)
            val restored = GameLogic.undoMove(state.tubes, lastMove)
            val restoredMasks = undoMoveMysteryMasks(state.mysteryMasks, lastMove, restored)
            _uiState.update {
                it.copy(
                    tubes = restored,
                    mysteryMasks = restoredMasks,
                    selectedTube = null,
                    canUndo = history.isNotEmpty(),
                    freeUndosRemaining = freeUndos,
                    status = GameStatus.Playing,
                    hintMove = null,
                )
            }
            startTimerIfNeeded()
            persistInProgress()
        }
    }

    private fun handleRestart() {
        val state = _uiState.value
        if (state.isAnimating || state.isLoading) return
        loadLevel(state.levelId, forceFresh = true)
    }

    private fun handleAddTube() {
        val state = _uiState.value
        if (state.isAnimating || state.isLoading || !state.extraTubeAvailable) return
        if (state.status == GameStatus.Won) return

        viewModelScope.launch {
            val success = when {
                state.extraTubeTokens > 0 -> progressRepository.useExtraTubeToken()
                state.coins >= GameEconomy.EXTRA_TUBE_COST -> progressRepository.spendCoins(GameEconomy.EXTRA_TUBE_COST)
                else -> false
            }

            if (!success) {
                shakeSeq++
                _uiState.update {
                    it.copy(
                        invalidShakeTube = 0,
                        invalidShakeToken = shakeSeq,
                    )
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return@launch
            }

            extraTubeUsed = true
            val updatedTubes = state.tubes + listOf(emptyList())
            val updatedMasks = state.mysteryMasks + listOf(emptyList())
            _uiState.update {
                it.copy(
                    tubes = updatedTubes,
                    mysteryMasks = updatedMasks,
                    extraTubeAvailable = false,
                    selectedTube = null,
                    status = GameStatus.Playing,
                    hintMove = null,
                )
            }
            startTimerIfNeeded()
            persistInProgress()
        }
    }

    private fun handleHint() {
        val state = _uiState.value
        if (state.isAnimating || state.isLoading || state.isSolvingHint) return
        if (state.status != GameStatus.Playing) return

        viewModelScope.launch {
            val paid = progressRepository.spendCoins(GameEconomy.HINT_COST)
            if (!paid) {
                shakeSeq++
                _uiState.update {
                    it.copy(
                        invalidShakeTube = 0,
                        invalidShakeToken = shakeSeq,
                    )
                }
                _effects.tryEmit(GameEffect.InvalidMove)
                return@launch
            }
            _uiState.update { it.copy(isSolvingHint = true) }
            val move = Solver.hint(
                tubes = state.tubes,
                capacity = state.capacity,
                multiMove = currentSettings.multiMove,
                timeoutMs = 2_000L,
                dispatcher = defaultDispatcher,
            )
            if (move != null) {
                hintsUsed++
            }
            _uiState.update {
                it.copy(
                    isSolvingHint = false,
                    hintMove = move?.let { m -> m.from to m.to },
                )
            }
            persistInProgress()
        }
    }

    private fun handleNextLevel() {
        val state = _uiState.value
        if (state.isLanDuel) {
            lanDuelTransport.requestRematch()
            return
        }
        val nextId = when {
            state.isDuel -> state.levelId
            state.isDaily -> 1
            else -> state.levelId + 1
        }
        loadLevel(nextId, forceFresh = true)
    }

    private fun startBotDuelIfNeeded() {
        botJob?.cancel()
        val state = _uiState.value
        if (!isScreenActive || !state.isDuel || state.status != GameStatus.Playing || state.isLoading || state.botTotalMoves <= 0) {
            return
        }
        val delayMs = state.botDifficulty?.delayMs ?: 1_200L
        botJob = viewModelScope.launch {
            while (true) {
                delay(delayMs)
                val cur = _uiState.value
                if (!isScreenActive || cur.status != GameStatus.Playing) continue
                val nextBotMoves = cur.botMoves + 1
                if (nextBotMoves >= cur.botTotalMoves) {
                    timerJob?.cancel()
                    _uiState.update {
                        it.copy(
                            botMoves = cur.botTotalMoves,
                            duelBotWon = true,
                            status = GameStatus.Stuck,
                        )
                    }
                    break
                } else {
                    _uiState.update { it.copy(botMoves = nextBotMoves) }
                }
            }
        }
    }

    private fun startTimerIfNeeded() {
        timerJob?.cancel()
        if (!isScreenActive || _uiState.value.status != GameStatus.Playing || _uiState.value.isLoading) {
            return
        }
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                if (_uiState.value.status == GameStatus.Playing && isScreenActive) {
                    _uiState.update { it.copy(elapsedMs = it.elapsedMs + 1_000L) }
                }
            }
        }
    }

    private suspend fun persistInProgress() {
        val state = _uiState.value
        if (state.isDuel || state.isLanDuel || state.tubes.isEmpty() || state.status == GameStatus.Won) return
        progressRepository.saveInProgress(
            InProgress(
                levelId = state.levelId,
                tubes = state.tubes,
                moves = state.moves,
                elapsedMs = state.elapsedMs,
                history = history.map { MoveDto(it.from, it.to, it.count) },
                extraTubeUsed = extraTubeUsed,
                hintsUsed = hintsUsed,
                dailyEpochDay = if (state.isDaily) currentEpochDay() else null,
                freeUndosRemaining = freeUndos,
                mysteryMasks = state.mysteryMasks,
                maxMoves = state.maxMoves,
            )
        )
    }

    override fun onCleared() {
        timerJob?.cancel()
        botJob?.cancel()
        if (_uiState.value.isLanDuel) {
            lanDuelTransport.close()
        }
        super.onCleared()
    }

    private fun emptyMysteryMasks(tubes: List<Tube>): List<List<Boolean>> =
        tubes.map { tube -> List(tube.size) { false } }

    private fun buildMysteryMasks(tubes: List<Tube>, count: Int, seed: Long): List<List<Boolean>> {
        val masks = tubes.map { tube -> MutableList(tube.size) { false } }
        val candidates = mutableListOf<Pair<Int, Int>>()
        tubes.forEachIndexed { tIdx, tube ->
            for (sIdx in 0 until tube.lastIndex) {
                candidates += tIdx to sIdx
            }
        }
        val rnd = kotlin.random.Random(seed + 31_337L)
        candidates.shuffle(rnd)
        candidates.take(count.coerceAtMost(candidates.size)).forEach { (tIdx, sIdx) ->
            masks[tIdx][sIdx] = true
        }
        return masks.map { it.toList() }
    }

    private fun revealTopBalls(masks: List<List<Boolean>>): List<List<Boolean>> =
        masks.map { tubeMask ->
            if (tubeMask.isEmpty()) emptyList()
            else tubeMask.mapIndexed { idx, hidden -> if (idx == tubeMask.lastIndex) false else hidden }
        }

    private fun applyMoveToMysteryMasks(
        masks: List<List<Boolean>>,
        move: Move,
        nextTubes: List<Tube>,
    ): List<List<Boolean>> {
        if (masks.size != nextTubes.size) return emptyMysteryMasks(nextTubes)
        val next = masks.map { it.toMutableList() }
        val actualCount = minOf(move.count, next[move.from].size)
        repeat(actualCount) {
            next[move.from].removeAt(next[move.from].lastIndex)
            next[move.to].add(false)
        }
        return revealTopBalls(next.map { it.toList() })
    }

    private fun undoMoveMysteryMasks(
        masks: List<List<Boolean>>,
        move: Move,
        restoredTubes: List<Tube>,
    ): List<List<Boolean>> {
        if (masks.size != restoredTubes.size) return emptyMysteryMasks(restoredTubes)
        val next = masks.map { it.toMutableList() }
        val actualCount = minOf(move.count, next[move.to].size)
        repeat(actualCount) {
            next[move.to].removeAt(next[move.to].lastIndex)
            next[move.from].add(false)
        }
        return revealTopBalls(next.map { it.toList() })
    }
}
