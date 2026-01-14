document.addEventListener('DOMContentLoaded', () => {
    const titleScreen = document.getElementById('screen-title');
    const menuScreen = document.getElementById('screen-main-menu');
    const newGameButton = document.getElementById('btn-new-game');
    
    const nameScreen = document.getElementById('screen-name-entry');
    const nameInput = document.getElementById('player-name-input');
    const startGameButton = document.getElementById('btn-start-game');
    const cancelNameButton = document.getElementById('btn-cancel-name');
    
    const bgm = document.getElementById('title-bgm');

    let hasMovedOn = false;

    function goToMenu() {
        if (hasMovedOn) return;
        hasMovedOn = true;

        if (titleScreen) {
            titleScreen.classList.remove('active');
            titleScreen.classList.add('hidden');
        }
        if (menuScreen) {
            menuScreen.classList.remove('hidden');
            menuScreen.classList.add('active');
        }

        bgm.volume = 0.5;
        bgm.play();
    }

    // Press any key, click, or tap → go to main menu
    window.addEventListener('keydown', goToMenu);
    window.addEventListener('click', goToMenu);
    window.addEventListener('touchstart', goToMenu);

    // New Game button → open name entry screen
    if (newGameButton) {
        newGameButton.addEventListener('click', () => {
            if (menuScreen) {
                menuScreen.classList.remove('active');
                menuScreen.classList.add('hidden');
            }
            if (nameScreen) {
                nameScreen.classList.remove('hidden');
                nameScreen.classList.add('active');
            }
            if (nameInput) {
                nameInput.focus();
            }
        });
    }

    // Begin Adventure button → start game with chosen name
    if (startGameButton && nameInput) {
        const startGame = () => {
            let name = nameInput.value.trim();
            if (!name) {
                name = 'Hero'; // fallback
            }
            const encoded = encodeURIComponent(name);
            window.location.href = `/cmdrogue/game?name=${encoded}`;
        };

        startGameButton.addEventListener('click', startGame);

        // Pressing Enter in the text box also starts the game
        nameInput.addEventListener('keyup', (evt) => {
            if (evt.key === 'Enter') {
                startGame();
            }
        });
    }

    // Back button → return to main menu
    if (cancelNameButton) {
        cancelNameButton.addEventListener('click', () => {
            if (nameScreen) {
                nameScreen.classList.remove('active');
                nameScreen.classList.add('hidden');
            }
            if (menuScreen) {
                menuScreen.classList.remove('hidden');
                menuScreen.classList.add('active');
            }
            if (bgm && typeof bgm.play === 'function') {
                bgm.play();
            }
        });
    }
});
