package com.mathmagic.domain.generator

import com.mathmagic.domain.model.Difficulty
import com.mathmagic.domain.model.GameMode
import com.mathmagic.domain.model.Question
import javax.inject.Inject
import kotlin.random.Random

class QuestionGenerator @Inject constructor() {

    fun generate(mode: GameMode, difficulty: Difficulty): Question {
        if (Random.nextFloat() < 0.18f && mode !is GameMode.Classic.Fractions) {
            return generateSequence(difficulty)
        }
        return when (mode) {
            is GameMode.Classic.Counting -> generateCounting(difficulty)
            is GameMode.Classic.AddSubtract -> generateAddSub(difficulty)
            is GameMode.Classic.MultiplyDivide -> generateMult(difficulty)
            is GameMode.Classic.Fractions -> generateFraction(difficulty)
            else -> generateTextQuestion(difficulty).toQuestion()
        }
    }

    fun generateTextQuestion(difficulty: Difficulty): TextQuestion {
        val r = Random.nextFloat()
        return if (difficulty == Difficulty.EASY) {
            when {
                r < 0.35f -> { val a = rnd(1, 12); val b = rnd(1, 12); TextQuestion("$a + $b = ?", a + b) }
                r < 0.65f -> { val a = rnd(5, 18); val b = rnd(1, a - 1); TextQuestion("$a − $b = ?", a - b) }
                else -> { val a = rnd(2, 5); val b = rnd(1, 6); TextQuestion("$a × $b = ?", a * b) }
            }
        } else {
            when {
                r < 0.28f -> { val a = rnd(10, 45); val b = rnd(8, 35); TextQuestion("$a + $b = ?", a + b) }
                r < 0.50f -> { val a = rnd(20, 65); val b = rnd(8, a - 5); TextQuestion("$a − $b = ?", a - b) }
                r < 0.72f -> { val a = rnd(3, 12); val b = rnd(3, 12); TextQuestion("$a × $b = ?", a * b) }
                r < 0.88f -> { val b = rnd(2, 9); val a = rnd(2, 12); TextQuestion("${a * b} ÷ $b = ?", a) }
                else -> { val b = rnd(4, 12); val a = rnd(6, 25); TextQuestion("? + $b = ${a + b}", a) }
            }
        }
    }

    private fun generateCounting(difficulty: Difficulty): Question {
        val max = if (difficulty == Difficulty.HARD) 18 else 12
        val n = rnd(1, max)
        val emojis = listOf("🍎", "⭐", "🐱", "🦋", "🍭", "🎈", "🐸", "🌸", "🐥", "🍩", "🍓", "🐶", "🌻", "🍊", "🍇", "🐠", "🏀", "🌈")
        val emoji = emojis.random()
        if (difficulty == Difficulty.HARD && n >= 4 && Random.nextFloat() < 0.4f) {
            val target = rnd(maxOf(n + 2, 12), 20)
            val answer = target - n
            return Question(
                label = "How many more to make $target?",
                visualEmojis = emoji.repeat(n),
                options = makeOptions(answer, 1, 14),
                answer = answer.toString(),
            )
        }
        return Question(
            label = "How many can you count?",
            visualEmojis = emoji.repeat(n),
            options = makeOptions(n, 1, max + 3),
            answer = n.toString(),
        )
    }

    private fun generateAddSub(difficulty: Difficulty): Question {
        val r = Random.nextFloat()
        return if (difficulty == Difficulty.EASY) {
            when {
                r > 0.45f -> { val a = rnd(1, 12); val b = rnd(1, 12); Question(label = "What is the answer?", text = "$a + $b = ?", options = makeOptions(a + b, 1, 25), answer = (a + b).toString()) }
                else -> { val a = rnd(5, 18); val b = rnd(1, a - 1); Question(label = "What is the answer?", text = "$a − $b = ?", options = makeOptions(a - b, 0, 18), answer = (a - b).toString()) }
            }
        } else {
            when {
                r < 0.28f -> { val a = rnd(12, 45); val b = rnd(8, 35); Question(label = "What is the answer?", text = "$a + $b = ?", options = makeOptions(a + b, 12, 82, 2), answer = (a + b).toString()) }
                r < 0.52f -> { val a = rnd(25, 65); val b = rnd(8, a - 5); Question(label = "What is the answer?", text = "$a − $b = ?", options = makeOptions(a - b, 0, 58, 2), answer = (a - b).toString()) }
                r < 0.72f -> { val b = rnd(4, 16); val a = rnd(6, 28); Question(label = "Find the missing number!", text = "? + $b = ${a + b}", options = makeOptions(a, 1, 32), answer = a.toString()) }
                else -> { val a = rnd(3, 12); val b = rnd(3, 12); val c = rnd(2, 10); Question(label = "Add all three!", text = "$a + $b + $c = ?", options = makeOptions(a + b + c, 5, 36, 2), answer = (a + b + c).toString()) }
            }
        }
    }

    private fun generateMult(difficulty: Difficulty): Question {
        val r = Random.nextFloat()
        return if (difficulty == Difficulty.EASY) {
            val a = rnd(2, 5); val b = rnd(1, 6)
            Question(label = "What is the answer?", text = "$a × $b = ?", options = makeOptions(a * b, 2, 32), answer = (a * b).toString())
        } else {
            when {
                r < 0.32f -> { val a = rnd(3, 12); val b = rnd(3, 12); Question(label = "What is the answer?", text = "$a × $b = ?", options = makeOptions(a * b, 6, 150, 2), answer = (a * b).toString()) }
                r < 0.60f -> { val b = rnd(2, 9); val a = rnd(2, 12); Question(label = "What is the answer?", text = "${a * b} ÷ $b = ?", options = makeOptions(a, 1, 20), answer = a.toString()) }
                else -> { val b = rnd(2, 9); val a = rnd(2, 12); Question(label = "Find the missing number!", text = "? × $b = ${a * b}", options = makeOptions(a, 1, 20), answer = a.toString()) }
            }
        }
    }

    private fun generateFraction(difficulty: Difficulty): Question {
        if (difficulty == Difficulty.EASY) {
            val pool = listOf(1 to 2, 1 to 4, 2 to 4, 3 to 4, 1 to 3, 2 to 3)
            val (n, d) = pool.random()
            val ans = "$n/$d"
            val allOpts = listOf("1/2", "1/4", "2/4", "3/4", "1/3", "2/3")
            return Question(
                label = "What fraction is colored?",
                fraction = Question.Fraction(n, d),
                options = (listOf(ans) + allOpts.filter { it != ans }.shuffled().take(3)).shuffled(),
                answer = ans,
            )
        }
        if (Random.nextFloat() < 0.5f) {
            val all = listOf(1 to 2, 1 to 3, 2 to 3, 1 to 4, 3 to 4, 1 to 5, 2 to 5, 3 to 5, 4 to 5, 1 to 6, 5 to 6)
            val (n, d) = all.random()
            val ans = "$n/$d"
            val allS = all.map { (nn, dd) -> "$nn/$dd" }
            return Question(
                label = "What fraction is colored?",
                fraction = Question.Fraction(n, d),
                options = (listOf(ans) + allS.filter { it != ans }.shuffled().take(3)).shuffled(),
                answer = ans,
            )
        }
        data class FracItem(val s: String, val v: Double)
        val fracs = listOf(
            FracItem("1/2", 0.5), FracItem("1/3", 0.333), FracItem("2/3", 0.667),
            FracItem("1/4", 0.25), FracItem("3/4", 0.75), FracItem("1/5", 0.2),
            FracItem("3/5", 0.6), FracItem("1/6", 0.167), FracItem("5/6", 0.833),
        )
        var i = rnd(0, fracs.size - 1)
        var j = rnd(0, fracs.size - 1)
        var attempts = 0
        while ((j == i || Math.abs(fracs[i].v - fracs[j].v) < 0.06) && attempts++ < 100) {
            j = rnd(0, fracs.size - 1)
        }
        val ans = if (fracs[i].v > fracs[j].v) fracs[i].s else fracs[j].s
        return Question(
            label = "Which fraction is bigger?",
            text = "${fracs[i].s}  vs  ${fracs[j].s}",
            options = (listOf(fracs[i].s, fracs[j].s) + fracs.filterIndexed { idx, _ -> idx != i && idx != j }.map { it.s }.shuffled().take(2)).shuffled(),
            answer = ans,
        )
    }

    private fun generateSequence(difficulty: Difficulty): Question {
        data class SeqItem(val seq: List<Int>, val ans: Int, val label: String)
        val easy = listOf(
            SeqItem(listOf(2, 4, 6, 8), 10, "Count by 2s!"),
            SeqItem(listOf(5, 10, 15, 20), 25, "Count by 5s!"),
            SeqItem(listOf(1, 3, 5, 7), 9, "Odd numbers!"),
            SeqItem(listOf(10, 20, 30, 40), 50, "Count by 10s!"),
            SeqItem(listOf(3, 6, 9, 12), 15, "Count by 3s!"),
            SeqItem(listOf(2, 4, 8, 16), 32, "Each number doubles!"),
        )
        val hard = listOf(
            SeqItem(listOf(4, 8, 12, 16), 20, "Count by 4s!"),
            SeqItem(listOf(7, 14, 21, 28), 35, "Count by 7s!"),
            SeqItem(listOf(100, 90, 80, 70), 60, "Count down by 10s!"),
            SeqItem(listOf(50, 45, 40, 35), 30, "Count down by 5s!"),
            SeqItem(listOf(1, 4, 9, 16), 25, "Square numbers!"),
            SeqItem(listOf(3, 6, 12, 24), 48, "Doubles each time!"),
            SeqItem(listOf(2, 5, 8, 11), 14, "Add 3 each time!"),
        )
        val pool = if (difficulty == Difficulty.EASY) easy else hard
        val item = pool.random()
        return Question(
            label = "${item.label} What comes next?",
            sequence = item.seq,
            options = makeOptions(item.ans, 1, maxOf(item.ans + 15, 20)),
            answer = item.ans.toString(),
        )
    }

    fun makeOptions(answer: Int, lo: Int, hi: Int, step: Int = 1): List<String> {
        val set = mutableSetOf(answer)
        var attempts = 0
        while (set.size < 4 && attempts++ < 200) {
            val v = answer + (rnd(-4, 4) * step)
            if (v != answer && v >= lo && v <= hi) set.add(v)
        }
        var e = lo
        while (set.size < 4) {
            if (!set.contains(e)) set.add(e)
            e += step
        }
        return set.map { it.toString() }.shuffled()
    }

    private fun rnd(lo: Int, hi: Int) = Random.nextInt(lo, hi + 1)

    data class TextQuestion(val questionText: String, val answer: Int) {
        fun toQuestion() = Question(label = "What is the answer?", text = questionText, answer = answer.toString())
    }
}
