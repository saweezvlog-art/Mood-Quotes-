package com.example.data.repository

import com.example.data.api.GeneratedQuote
import kotlin.random.Random

object FallbackQuotes {
    private val gratefulQuotes = listOf(
        GeneratedQuote(
            quote = "Gratitude turns what we have into enough, and more.",
            author = "Melody Beattie",
            reflection = "Take a moment to fully feel the appreciation for the small details in your day. When we appreciate what is here, we invite abundance into our lives.",
            exercise = "Write down three very specific things you are grateful for today (e.g., the taste of warm coffee, a friendly text message, or a soft bed)."
        ),
        GeneratedQuote(
            quote = "Wear gratitude like a cloak and it will feed every corner of your life.",
            author = "Rumi",
            reflection = "Appreciating the present moment is an active shield against despair. Let your heart rest in what is working today, even if other things are still unfolding.",
            exercise = "Close your eyes and breathe deeply for 1 minute, repeating mentally: 'Thank you for this breath, thank you for this moment.'"
        )
    )

    private val anxiousQuotes = listOf(
        GeneratedQuote(
            quote = "You don't have to control your thoughts. You just have to stop letting them control you.",
            author = "Dan Millman",
            reflection = "Anxiety is simply a wave of energy passing through your body. You are not the storm; you are the sky that holds it. It will pass.",
            exercise = "Box breathing: Inhale for 4 seconds, hold for 4 seconds, exhale for 4 seconds, hold for 4 seconds. Repeat 4 times."
        ),
        GeneratedQuote(
            quote = "Do not anticipate trouble, or worry about what may never happen. Keep in the sunlight.",
            author = "Benjamin Franklin",
            reflection = "Our minds create scenarios that never come to pass. Ground yourself in the present room, with present sounds and present sights.",
            exercise = "Look around you and name 5 things you can see, 4 things you can touch, 3 things you can hear, 2 things you can smell, and 1 thing you can taste."
        )
    )

    private val tiredQuotes = listOf(
        GeneratedQuote(
            quote = "Rest is not idleness, and to lie sometimes on the grass under trees... is by no means a waste of time.",
            author = "John Lubbock",
            reflection = "Your productivity does not define your worth. Being tired is your body's holy request for recovery. Honoring it is a form of courage.",
            exercise = "Perform a digital detox for 30 minutes. Turn off all screens, dim the lights, and rest without feeling like you need to accomplish anything."
        ),
        GeneratedQuote(
            quote = "Tired minds don't plan well. Rest first, decide later.",
            author = "Unknown",
            reflection = "When you are exhausted, every problem looks like an insurmountable wall. Give yourself permission to pause. The world can wait until tomorrow.",
            exercise = "Sit comfortably, roll your shoulders back slowly 5 times, let your jaw relax, and let your hands rest completely empty on your lap."
        )
    )

    private val sadQuotes = listOf(
        GeneratedQuote(
            quote = "The wound is the place where the Light enters you.",
            author = "Rumi",
            reflection = "It is completely okay to not be okay. Sadness is not a failure of strength; it is a sign of your beautiful humanity and deep capacity to feel.",
            exercise = "Place a hand over your heart, breathe in slowly, and tell yourself: 'I am safe, I am loved, and this feeling is allowed to be here.'"
        ),
        GeneratedQuote(
            quote = "Even the darkest night will end and the sun will rise.",
            author = "Victor Hugo",
            reflection = "Sadness can feel like a heavy blanket that will never lift, but emotions are constantly moving river-flows. Be gentle with your tender spirit today.",
            exercise = "Wrap yourself in a warm blanket, sip a hot drink slowly, and write a letter of compassion to yourself as if you were speaking to a dear friend."
        )
    )

    private val excitedQuotes = listOf(
        GeneratedQuote(
            quote = "Nothing great was ever achieved without enthusiasm.",
            author = "Ralph Waldo Emerson",
            reflection = "This vibrant energy is a superpower! Channel your excitement into positive action, but remember to stay anchored so you don't burn out.",
            exercise = "Pick one project or goal that is calling to you today, and take one small, focused, 15-minute action step toward it."
        ),
        GeneratedQuote(
            quote = "The future belongs to those who believe in the beauty of their dreams.",
            author = "Eleanor Roosevelt",
            reflection = "Your enthusiasm is infectious. Share this joy with someone else—energy multiplied is one of the most beautiful gifts we can offer.",
            exercise = "Reach out to a close friend or family member and share a piece of good news or simply thank them for being in your life."
        )
    )

    private val peacefulQuotes = listOf(
        GeneratedQuote(
            quote = "Quiet the mind and the soul will speak.",
            author = "Ma Jaya Sati Bhagavati",
            reflection = "Peace is not the absence of trouble, but the presence of stillness within. Cherish this calm space and let it replenish your inner reserves.",
            exercise = "Sit in stillness for 5 minutes. Observe your breath without trying to change it. Notice the quiet space between each inhale and exhale."
        ),
        GeneratedQuote(
            quote = "Peace is a day-to-day journey, the path of a thousand quiet steps.",
            author = "Unknown",
            reflection = "When your outer world is still, your inner world can align. Use this peaceful day to build roots of stability that will support you in noisier times.",
            exercise = "Take a slow 10-minute walk outside, focusing entirely on the sensation of your feet touching the earth with each step."
        )
    )

    fun getFallbackQuote(mood: String): GeneratedQuote {
        val list = when (mood.lowercase()) {
            "grateful" -> gratefulQuotes
            "anxious" -> anxiousQuotes
            "tired" -> tiredQuotes
            "sad" -> sadQuotes
            "excited" -> excitedQuotes
            else -> peacefulQuotes
        }
        return list[Random.nextInt(list.size)]
    }
}
