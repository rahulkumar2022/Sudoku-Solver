# Sudoku Android App

A fully-featured offline Sudoku game built with **Jetpack Compose** and **Kotlin**, featuring puzzle generation, solving algorithms, persistent storage, and a modern Material Design 3 UI.

## ✨ Features

### Core Gameplay

- **Generate Valid Puzzles**: Creates 9×9 Sudoku puzzles with guaranteed unique solutions
- **Four Difficulty Levels**: Easy, Medium, Hard, and Expert with appropriate clue counts
- **Interactive Grid**: Tap cells to select, tap numbers to fill
- **Smart Conflict Detection**: Automatically highlights incorrect entries
- **Notes/Pencil Mode**: Add candidate numbers to cells for strategic solving
- **Hint System**: Limited hints per game (difficulty-based)
- **Undo/Redo**: Full move history with unlimited undo/redo

### Game Management

- **Timer**: Tracks elapsed time for each game
- **Pause/Resume**: Pause the game and resume later
- **Auto-Save**: Automatically saves progress every 30 seconds
- **Resume Game**: Continue your last unfinished game from the main menu
- **Statistics**: Track games played, completed, best times, and averages per difficulty

### UI/UX

- **Modern Design**: Material Design 3 with Jetpack Compose
- **Dark/Light Theme**: Automatic theme based on system settings
- **Responsive Layout**: Optimized for both phones and tablets
- **Accessibility**: Clear visual indicators and high contrast
- **Intuitive Controls**: Number pad, control buttons, and grid interactions

### Technical Features

- **MVVM Architecture**: Clean separation of concerns with ViewModel and StateFlow
- **Room Database**: Persistent storage for games and statistics
- **Backtracking Solver**: Efficient algorithm with early-exit optimization
- **Uniqueness Checker**: Ensures each puzzle has exactly one solution
- **Unit Tests**: Comprehensive tests for solver and generator algorithms

## 🏗️ Architecture

```
app/
├── data/
│   ├── dao/              # Room Data Access Objects
│   ├── database/         # Room Database configuration
│   ├── model/            # Entities and data models
│   └── repository/       # Repository pattern for data access
├── domain/
│   ├── SudokuSolver.kt   # Backtracking solver algorithm
│   └── SudokuGenerator.kt # Puzzle generation with difficulty levels
├── ui/
│   ├── components/       # Reusable Compose UI components
│   ├── screens/          # Screen-level composables
│   ├── theme/            # Material Design 3 theme
│   └── viewmodel/        # ViewModels with StateFlow
└── SudokuApplication.kt  # Application class for DI
```

### Key Components

#### Domain Layer

- **SudokuSolver**: Implements backtracking algorithm for solving puzzles and counting solutions
- **SudokuGenerator**: Generates complete boards and removes cells based on difficulty

#### Data Layer

- **GameEntity**: Stores game state (board, notes, moves, time)
- **StatisticsEntity**: Tracks performance metrics per difficulty
- **GameRepository**: Manages data operations with DAOs

#### UI Layer

- **SudokuViewModel**: Manages game state with StateFlow
- **GameScreen**: Main game interface with grid and controls
- **MenuScreen**: Start new games, resume, and view statistics

## 🚀 Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- Android SDK API 26+ (Android 8.0 Oreo)
- Kotlin 1.9.0
- Gradle 8.2.1

### Installation

1. **Clone or open the project in Android Studio**

   ```bash
   cd /Users/rahulgupta/Desktop/Android\ App/SudokuSolver
   ```

2. **Sync Gradle dependencies**

   - Open the project in Android Studio
   - Wait for Gradle sync to complete
   - All dependencies will be downloaded automatically

3. **Build the project**

   - Click `Build > Make Project` or press `Ctrl+F9` (Windows/Linux) / `Cmd+F9` (Mac)

4. **Run on emulator or device**
   - Click the Run button or press `Shift+F10` (Windows/Linux) / `Ctrl+R` (Mac)
   - Select your target device or create a new emulator
   - App will install and launch automatically

### Running Tests

#### Unit Tests

Run the solver and generator unit tests:

```bash
./gradlew test
```

Or in Android Studio:

- Right-click on `app/src/test/java` folder
- Select `Run 'Tests in...'`

Tests include:

- **SudokuSolverTest**: Validates solving algorithm, conflict detection, and candidate generation
- **SudokuGeneratorTest**: Ensures puzzles are valid, solvable, and have unique solutions

## 🎮 How to Play

### Starting a Game

1. Launch the app
2. Tap **"New Game"** button
3. Select difficulty: Easy, Medium, Hard, or Expert
4. The puzzle will generate (may take a few seconds for harder difficulties)

### Playing

1. **Select a cell**: Tap any empty cell in the grid
2. **Enter a number**: Tap a number (1-9) on the number pad
3. **Clear a cell**: Tap the ✕ button or tap the same number again
4. **Pencil mode**: Tap the pencil icon to toggle notes mode
   - In pencil mode, numbers are added as small notes in the cell
   - Useful for marking candidate numbers
5. **Use hints**: Tap the lightbulb icon (limited per game)
6. **Undo/Redo**: Use arrow buttons to undo or redo moves

### Visual Indicators

- **Blue highlight**: Selected cell and related row/column/box
- **Red highlight**: Cells with conflicts (incorrect values)
- **Bold numbers**: Original puzzle clues (cannot be modified)
- **Regular numbers**: Your filled values
- **Small numbers**: Pencil notes/candidates

### Game Controls

- **Pause**: Click the pause icon in the top bar
- **Menu**: Return to main menu (auto-saves progress)
- **Timer**: Displays elapsed time in MM:SS format

### Winning

- Complete the puzzle with all correct values
- View your completion time and statistics
- Return to menu to start a new game

## 📊 Statistics

Track your performance across all difficulty levels:

- **Games Played**: Total number of games started
- **Games Completed**: Successfully finished puzzles
- **Best Time**: Fastest completion time per difficulty
- **Average Time**: Mean completion time

Access statistics from the main menu.

## 🔧 Configuration

### Difficulty Settings

Configured in `SudokuGenerator.kt`:

- **Easy**: ~35-40 cells removed, 5 hints
- **Medium**: ~45-50 cells removed, 4 hints
- **Hard**: ~52-56 cells removed, 3 hints
- **Expert**: ~58-62 cells removed, 2 hints

### Auto-Save Interval

Set in `SudokuViewModel.kt`:

```kotlin
delay(30000) // Auto-save every 30 seconds
```

### Theme

The app automatically follows system theme (light/dark mode).

## 🧪 Testing

### Unit Test Coverage

- Solver correctness and validation
- Solution counting with early exit
- Puzzle generation at all difficulty levels
- Unique solution verification
- Board copying and data integrity

### Running Tests

```bash
# Run all unit tests
./gradlew test

# Run specific test class
./gradlew test --tests SudokuSolverTest

# Run with coverage
./gradlew testDebugUnitTestCoverage
```

## 📱 Build Variants

### Debug Build

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release Build

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

Note: Release builds require signing configuration.

## 🛠️ Technologies Used

### Core

- **Kotlin**: Primary programming language
- **Jetpack Compose**: Modern declarative UI framework
- **Material Design 3**: UI design system

### Architecture Components

- **ViewModel**: UI-related data holder
- **StateFlow**: Reactive state management
- **Room**: SQLite database abstraction
- **Coroutines**: Asynchronous programming

### Dependencies

- `androidx.compose.material3`: Material Design 3 components
- `androidx.room`: Database persistence
- `androidx.lifecycle`: ViewModel and lifecycle management
- `kotlinx.coroutines`: Coroutine support
- `junit`: Unit testing framework

## 🎯 Key Algorithms

### Backtracking Solver

```kotlin
fun solve(board: Array<IntArray>): Boolean {
    // Find empty cell
    // Try numbers 1-9
    // Recursively solve
    // Backtrack if needed
}
```

### Puzzle Generation

1. Fill diagonal 3×3 boxes (independent)
2. Solve remaining cells
3. Remove cells randomly while maintaining unique solution
4. Verify uniqueness by counting solutions (early exit at 2)

### Solution Counting

Uses backtracking with early exit optimization:

- Stops counting at specified limit (typically 2)
- Efficiently verifies uniqueness without finding all solutions

## 📄 License

This is a sample educational project. Feel free to use and modify as needed.

## 🤝 Contributing

This is a complete, standalone project. If you'd like to enhance it:

1. Add more difficulty levels
2. Implement additional solving techniques (naked pairs, etc.)
3. Add puzzle patterns or templates
4. Implement multiplayer or competitive modes
5. Add achievements and challenges

## 🐛 Troubleshooting

### Build Issues

- Ensure Android SDK is properly installed
- Sync Gradle files: `File > Sync Project with Gradle Files`
- Clean build: `Build > Clean Project` then `Build > Rebuild Project`

### Runtime Issues

- Check minimum API level (26+)
- Verify device has sufficient storage for database
- Clear app data if experiencing persistence issues

### Performance

- Puzzle generation may take longer for Expert difficulty (5-10 seconds)
- This ensures unique solutions with minimal clues
- Consider showing a progress indicator for user feedback

## 📞 Support

For issues or questions:

1. Check the troubleshooting section
2. Review the code comments and documentation
3. Examine the unit tests for usage examples

---

**Enjoy playing Sudoku! 🎉**
