package com.example.data.curriculum

import com.example.data.model.AchievementDef
import com.example.data.model.DailyQuestDef
import com.example.data.model.DailyQuestType
import com.example.data.model.PlayChallenge
import com.example.data.model.PlayGameMode
import com.example.ui.theme.PyAmber
import com.example.ui.theme.PyCoral
import com.example.ui.theme.PyLavender
import com.example.ui.theme.PyLime

val pyQuestAchievements: List<AchievementDef> = listOf(
    AchievementDef(
        id = "first_steps",
        name = "First Steps",
        description = "Completed your very first Python lesson.",
        requirement = "Complete 1 lesson",
        xpReward = 20,
        accent = PyAmber,
    ),
    AchievementDef(
        id = "python_explorer",
        name = "Python Explorer",
        description = "Explored the fundamentals across multiple lessons.",
        requirement = "Complete 5 lessons",
        xpReward = 40,
        accent = PyLime,
    ),
    AchievementDef(
        id = "debugging_rookie",
        name = "Debugging Rookie",
        description = "Started squashing real Python bugs in Play mode.",
        requirement = "Complete 1 Debugging Challenge level",
        xpReward = 25,
        accent = PyCoral,
    ),
    AchievementDef(
        id = "bug_hunter",
        name = "Bug Hunter",
        description = "Mastered bug-hunting across debugging challenges.",
        requirement = "Complete 3 Debugging Challenge levels",
        xpReward = 50,
        accent = PyCoral,
    ),
    AchievementDef(
        id = "streak_master",
        name = "Streak Master",
        description = "Built a strong daily Python learning habit.",
        requirement = "Reach a 3-day learning streak",
        xpReward = 45,
        accent = PyAmber,
    ),
    AchievementDef(
        id = "python_intermediate",
        name = "Python Intermediate",
        description = "Conquered functions and core data structures.",
        requirement = "Complete 15 lessons",
        xpReward = 75,
        accent = PyLavender,
    ),
    AchievementDef(
        id = "python_advanced",
        name = "Python Advanced",
        description = "Tackled OOP, files, decorators, and generators.",
        requirement = "Complete 25 lessons",
        xpReward = 100,
        accent = PyLavender,
    ),
    AchievementDef(
        id = "flask_explorer",
        name = "Flask Explorer",
        description = "Built routes and APIs in Introduction to Flask.",
        requirement = "Complete a Flask chapter lesson",
        xpReward = 60,
        accent = PyLime,
    ),
    AchievementDef(
        id = "python_master",
        name = "Python Master",
        description = "Completed every single lesson across all 15 chapters!",
        requirement = "Complete all 30 lessons",
        xpReward = 200,
        accent = PyAmber,
    ),
)

val pyQuestDailyQuests: List<DailyQuestDef> = listOf(
    DailyQuestDef("dq_lesson", "Complete 1 Lesson", "Pass any lesson assessment today.", 1, 20, DailyQuestType.COMPLETE_LESSON),
    DailyQuestDef("dq_questions", "Answer 5 Questions", "Answer 5 Python practice or quiz questions.", 5, 15, DailyQuestType.ANSWER_QUESTIONS),
    DailyQuestDef("dq_xp", "Earn 20 XP", "Collect 20 XP from lessons or Play games.", 20, 15, DailyQuestType.EARN_XP),
    DailyQuestDef("dq_debug", "Debug Sprint", "Finish a Debugging Challenge level in Play.", 1, 20, DailyQuestType.COMPLETE_DEBUG),
)

val pyQuestPlayChallenges: List<PlayChallenge> = listOf(
    // Python Quiz (3 levels)
    PlayChallenge("quiz_1", PlayGameMode.QUIZ, 1, "Level 1: Core Basics", "Which function displays output to the console in Python?", "___(\"PyQuest\")", listOf("echo", "print", "show", "console"), 1, "print() is Python's built-in console output function.", 15),
    PlayChallenge("quiz_2", PlayGameMode.QUIZ, 2, "Level 2: Collections", "Which collection forbids duplicate values automatically?", null, listOf("list", "tuple", "set", "str"), 2, "A set removes duplicate elements automatically.", 20),
    PlayChallenge("quiz_3", PlayGameMode.QUIZ, 3, "Level 3: Functions & OOP", "What does a Python function return if there is no return statement?", null, listOf("0", "False", "None", "\"\""), 2, "Functions without an explicit return implicitly return None.", 25),

    // Debugging Challenge (3 levels)
    PlayChallenge("debug_1", PlayGameMode.DEBUG, 1, "Level 1: Quote Mismatch", "Spot the fix for this broken print line:", "print(\"Level Up!')", listOf("print(\"Level Up!\")", "Print(\"Level Up!\")", "print(Level Up!)", "echo 'Level Up!'"), 0, "Opening and closing quotes must match.", 15),
    PlayChallenge("debug_2", PlayGameMode.DEBUG, 2, "Level 2: Pass-Mark Off-by-One", "Pass mark is 80% (4 of 5). Fix the bug:", "def passed(score):\n    return score > 4", listOf("return score >= 4", "return score == 5", "return score < 4", "return score != 4"), 0, "A score of 4 should pass, so use >= instead of >.", 20),
    PlayChallenge("debug_3", PlayGameMode.DEBUG, 3, "Level 3: List Alias Bug", "b.append(3) unexpectedly modified a. Fix it:", "a = [1, 2]\nb = a\nb.append(3)", listOf("b = a.copy()", "b == a", "b = [a]", "a = b"), 0, "b = a aliases the same list; use a.copy() to clone independently.", 25),

    // Predict the Output (3 levels)
    PlayChallenge("output_1", PlayGameMode.OUTPUT, 1, "Level 1: Floor Division", "What will this print?", "print(11 // 3, 11 % 3)", listOf("3 2", "3.6 2", "3 1", "4 2"), 0, "11 // 3 is 3 (quotient) and 11 % 3 is 2 (remainder).", 15),
    PlayChallenge("output_2", PlayGameMode.OUTPUT, 2, "Level 2: String Slicing", "Trace this slice carefully:", "word = \"PyQuest\"\nprint(word[2:5])", listOf("Que", "Ques", "yQu", "est"), 0, "Indices 2, 3, 4 are Q, u, e (stop index 5 is excluded).", 20),
    PlayChallenge("output_3", PlayGameMode.OUTPUT, 3, "Level 3: Comprehension", "What does this evaluate to?", "print([x * x for x in range(4) if x % 2 == 1])", listOf("[1, 9]", "[0, 4]", "[1, 4, 9]", "[9]"), 0, "Odd numbers in 0..3 are 1 and 3; squared they give [1, 9].", 25),

    // Code Completion (3 levels)
    PlayChallenge("complete_1", PlayGameMode.COMPLETE, 1, "Level 1: Dictionary Fallback", "Return 0 safely if 'streak' is missing:", "s = profile.___(\"streak\", 0)", listOf("pop", "get", "fetch", "find"), 1, "dict.get(key, default) prevents KeyError.", 15),
    PlayChallenge("complete_2", PlayGameMode.COMPLETE, 2, "Level 2: Loop with Index", "Get both index and lesson title:", "for i, t in ___(lessons):\n    print(i, t)", listOf("range", "zip", "enumerate", "items"), 2, "enumerate() pairs each index with its item.", 20),
    PlayChallenge("complete_3", PlayGameMode.COMPLETE, 3, "Level 3: Safe File Open", "Automatically close the file on exit:", "___ open(\"data.txt\", encoding=\"utf-8\") as f:\n    text = f.read()", listOf("try", "with", "using", "open"), 1, "The with context manager guarantees file closing.", 25),

    // Syntax Challenge (3 levels)
    PlayChallenge("syntax_1", PlayGameMode.SYNTAX, 1, "Level 1: Conditional Header", "Pick the valid Python syntax:", null, listOf("if x == 5:", "if (x = 5) {", "if x === 5:", "if x == 5 then"), 0, "Use == for equality and end the header with a colon.", 15),
    PlayChallenge("syntax_2", PlayGameMode.SYNTAX, 2, "Level 2: Empty Set", "Pick the valid way to create an empty set:", null, listOf("s = {}", "s = set()", "s = []", "s = ()"), 1, "{} creates an empty dict; set() creates an empty set.", 20),
    PlayChallenge("syntax_3", PlayGameMode.SYNTAX, 3, "Level 3: Flask Dynamic Route", "Pick the valid Flask integer route:", null, listOf("@app.route('/lvl/<int:id>')", "@app.url('/lvl/{int:id}')", "@route('/lvl/:id')", "@app.route('/lvl/[id]')"), 0, "Flask uses angle brackets with converters: <int:id>.", 25),
)
