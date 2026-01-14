document.addEventListener('DOMContentLoaded', function () {
    const cheatBox = document.getElementById('cheat-console');
    const cheatInput = document.getElementById('cheat-input');

    if (!cheatBox || !cheatInput) {
        console.warn('[CMDRogue] Cheat console elements not found in DOM.');
    }

    else {console.log('[CMDRogue] Cheat console JS loaded.');}

    document.addEventListener('keydown', function (e) {
        const active = document.activeElement;
        const isTyping =
            active &&
            (active.tagName === 'INPUT' ||
             active.tagName === 'TEXTAREA' ||
             active.isContentEditable);

        if (isTyping && e.key !== 'Escape') {
            return;
        }

        if (e.code === 'Backquote') {
            e.preventDefault();
            cheatBox.classList.toggle('visible');

            if (cheatBox.classList.contains('visible')) {
                cheatInput.focus();
                cheatInput.select();
            }
        } else if (e.key === 'Escape' && cheatBox.classList.contains('visible')) {
            cheatBox.classList.remove('visible');
            cheatInput.value = '';
        }
    });

    const root = document.getElementById('game-root');
    if (!root) {
        console.warn('[CMDRogue] game-root not found; skipping music init.');
        return;
    }

    const worldState = root.dataset.worldState; // "EXPLORING"/"COMBAT"
    const isGameOver  = root.dataset.gameOver === 'true';

    const LAST_STATE_KEY = "cmdr_music_state";
    const LAST_TIME_KEY  = "cmdr_music_time";
    const QUIT_FLAG_KEY  = "cmdr_music_quit";

    if (isGameOver) {
      sessionStorage.removeItem(LAST_STATE_KEY);
      sessionStorage.removeItem(LAST_TIME_KEY);
      sessionStorage.removeItem(QUIT_FLAG_KEY);
    }

    const exploring = document.getElementById("music-exploring");
    const combat    = document.getElementById("music-combat");
    const gameOver  = document.getElementById("music-gameOver");

    if (!exploring || !combat || !gameOver) return;

    const BASE_VOLUME = 0.25;
    exploring.volume = BASE_VOLUME;
    combat.volume    = BASE_VOLUME;
    gameOver.volume  = BASE_VOLUME;

    const lastState = sessionStorage.getItem(LAST_STATE_KEY);
    const lastTime  = parseFloat(sessionStorage.getItem(LAST_TIME_KEY) || "0");

    function pauseAll() {
        exploring.pause();
        combat.pause();
        gameOver.pause();
    }

    function safeSeek(track, time) {
        if (!track || isNaN(time)) return;
        try {
            track.currentTime = time;
        } catch (e) {
            // Some browsers can be picky, just ignore errors.
        }
    }

    function playTrackForState(state) {
        pauseAll();

        let track = null;
        if (state === "EXPLORING") {
            track = exploring;
        } else if (state === "COMBAT") {
            track = combat;
        } else if (state === "GAME_OVER") {
            track = gameOver;
        }

        if (!track) return;

        // If we stayed in the same world state, resume from lastTime.
        if (lastState === state && !isNaN(lastTime) && lastTime > 0) {
            safeSeek(track, lastTime);
        } else {
            // Swapped state (exploring <-> combat), start at beginning.
            track.currentTime = 0;
        }

        // Try to play; some browsers require a user gesture, but your button clicks help.
        const playPromise = track.play();
        if (playPromise && typeof playPromise.catch === "function") {
            playPromise.catch(function (err) {
                console.warn("Music play blocked:", err);
            });
        }
    }

    // Save current track time before leaving page
    window.addEventListener("beforeunload", function () {
        let playingState = null;
        if (!exploring.paused) {
            playingState = "EXPLORING";
        } else if (!combat.paused) {
            playingState = "COMBAT";
        }

        if (!gameOver.paused) {
            this.sessionStorage.removeItem(LAST_STATE_KEY);
            this.sessionStorage.removeItem(LAST_TIME_KEY);
            return;
        }

        if (playingState) {
            sessionStorage.setItem(LAST_STATE_KEY, playingState);
            const currentTime =
                playingState === "EXPLORING" ? exploring.currentTime : combat.currentTime;
            sessionStorage.setItem(LAST_TIME_KEY, String(currentTime));
        } else {
            sessionStorage.removeItem(LAST_STATE_KEY);
            sessionStorage.removeItem(LAST_TIME_KEY);
        }

        if (sessionStorage.getItem(QUIT_FLAG_KEY) === "true") {
            sessionStorage.removeItem(LAST_STATE_KEY);
            sessionStorage.removeItem(LAST_TIME_KEY);
            sessionStorage.removeItem(QUIT_FLAG_KEY);
            return;
        }
    });

    if (isGameOver) {
        playTrackForState("GAME_OVER");
    }

    else {
        playTrackForState(worldState);
    }

    function showQuitModal() {
      const backdrop = document.getElementById("quit-modal-backdrop");
      backdrop.classList.remove("cmdr-hidden");
      backdrop.setAttribute("aria-hidden", "false");
    }
    
    function hideQuitModal() {
      const backdrop = document.getElementById("quit-modal-backdrop");
      backdrop.classList.add("cmdr-hidden");
      backdrop.setAttribute("aria-hidden", "true");
    }
    
    // helper: submit a form with an action value even when we prevented the normal submit
    function submitAction(form, actionValue) {
      let hidden = form.querySelector('input[name="action"]');
      if (!hidden) {
        hidden = document.createElement("input");
        hidden.type = "hidden";
        hidden.name = "action";
        form.appendChild(hidden);
      }
      hidden.value = actionValue;
      form.submit();
    }
    
    const quitBtn = document.getElementById("btn-quit-game");
    if (quitBtn) {
      quitBtn.addEventListener("click", function (e) {
        e.preventDefault();            // stop immediate form submit
        showQuitModal();               // show confirmation modal
      });
  
      const quitForm = quitBtn.closest("form");
  
      const confirmBtn = document.getElementById("btn-quit-confirm");
      const cancelBtn  = document.getElementById("btn-quit-cancel");
  
      confirmBtn.addEventListener("click", function () {
        // mark that this unload is a true quit, so we don't save/resume music
        sessionStorage.setItem(QUIT_FLAG_KEY, "true");
    
        // submit the same action as the button would have
        if (quitForm) submitAction(quitForm, "quit_game");
      });
  
      cancelBtn.addEventListener("click", function () {
        hideQuitModal();
      });
  
      // optional: clicking outside modal closes it
      const backdrop = document.getElementById("quit-modal-backdrop");
      backdrop.addEventListener("click", function (evt) {
        if (evt.target === backdrop) hideQuitModal();
      });
    }

});