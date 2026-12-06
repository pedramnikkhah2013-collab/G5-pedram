package com.example.domain

object StoryCatalog {
    fun voiceFor(species: CreatureSpecies): CreatureVoiceSet = when (species) {
        CreatureSpecies.SPARK -> SPARK_VOICE
        CreatureSpecies.MOSS -> MOSS_VOICE
        CreatureSpecies.WAVE -> WAVE_VOICE
        CreatureSpecies.STAR -> STAR_VOICE
        CreatureSpecies.SHADOW -> SHADOW_VOICE
    }

    val NEUTRAL_LOADING_MESSAGES: List<String> = listOf(
        "جعبه‌ی چوبی جی ۵ روی میزت آماده‌ی شروعه... 📦",
        "پنج تخم مرموز توی جعبه‌ی جی ۵ منتظر انتخاب تو هستن ✨",
        "هر بار که مرور می‌کنی، مه فراموشی عقب می‌ره! 🌫️✨",
        "چیزی که یاد می‌گیری، تو ذهنت می‌مونه 🌟",
        "آماده‌ی انتخاب همراه و کمک‌دستِ یادگیریت هستی؟"
    )

    val NEUTRAL_NOTIFICATION_MESSAGES: List<String> = listOf(
        "وقت یه مرور کوتاهه تا مه فراموشی دور بمونه! ✨",
        "کارت‌هات آماده‌ی مرورن؛ نذار نورشون کم بشه 💡",
        "با چند دقیقه مرور، هر چی یاد گرفتی تو ذهنت می‌مونه 🌟"
    )

    val EGG_LOADING_MESSAGES: List<String> = listOf(
        "تخمت منتظرته! آماده چند تا مرور تازه هستی؟ 🥚✨",
        "با هر مرور، مه فراموشی عقب می‌ره و تخمت گرم‌تر می‌شه! 🌟",
        "هر کارت که مرور کنی، تخمت به باز شدن نزدیک‌تر می‌شه ✨",
        "بیا با هم چند کارت مرور کنیم تا یادگیریت تو ذهنت بمونه 🥚",
        "در جعبه‌ی جی ۵ باز می‌شه؛ تخمت آماده‌ی درخشیدنه! 📦"
    )

    val EGG_NOTIFICATION_MESSAGES: List<String> = listOf(
        "تخمت منتظرته! بیا مه فراموشی رو دور کنیم 🥚",
        "تخمت توی جعبه جی ۵ گرم‌تر شده و برای مرورت هورا می‌کشه ✨",
        "یه مرور کوتاه بزن تا هم یادت بمونه، هم به باز شدن تخمت نزدیک‌تر بشی! 🥚🌟",
        "کارت‌هات آماده‌ان؛ کمک‌دستِ کوچولوت منتظر شروع توئه 📦✨"
    )

    val EGG_TEASE_LINES: List<String> = listOf(
        "تخم یه چیزی حس می‌کنه... 🥚🤨",
        "تخم یه‌کم مشکوک لرزید... پنج تا «آسان» پشت‌سر هم؟ 🥚👀",
        "پوسته‌ی تخم قلقلکش اومد! همه‌ش که «آسان» بود! 🥚😄",
        "انگار از توی تخم یه ابرو بالا رفت... چه راحت می‌ری جلو! ✨🤨",
        "تخم با تعجب تکون خورد؛ انگار این کارت‌ها زیادی آسونن! 🥚😏",
        "یه لرزش بامزه‌ی تخمی! پشت‌سر هم «آسان» زدن هم عالمی داره! 🥚✨",
        "تخم زیرچشمی به صفحه‌ت نگاه می‌کنه... جدی همه رو بلدی؟ 🥚😜",
        "این‌همه «آسان» پشت‌سر هم؟ حتی تخم هم متعجب شد! 🥚😲",
        "پوسته یه تکونِ شوخ‌طبعانه خورد؛ انگار باورِش نمیشه! ✨🥚",
        "تخم داره با خودش می‌شمره: یکی، دو تا، پنج تا آسان! 🥚😂",
        "از توی جعبه‌ی جی ۵ یه خش‌خش مشکوک اومد... خیلی سریع نیستی؟ 📦🤨",
        "تخم یه‌کم سرش رو کج کرد؛ انگار می‌پرسه: واقعاً؟ 🥚😏",
        "این‌همه پشت‌سر هم «آسان» زدی که تخم نزدیک بود قل بخوره! 🥚😄",
        "پوسته‌ی تخم یه چشمکِ شیطون زد! عجب رکوردی! ✨😜",
        "تخم با ریتم کلیک‌های تو داره می‌لرزه... تند و بی‌توقف! 🥚⚡",
        "انگار کوچولوی توی تخم داره سوت می‌زنه از این همه سرعت! 🥚🎶",
        "تخم یه تپشِ متعجب زد؛ چه راحت از کارت‌ها رد می‌شی! 💓🤨",
        "جعبه جی ۵ داره می‌خنده! پنج تا «آسان» پشت‌سر هم کم نیست! 📦😄",
        "تخم یه‌لحظه ایستاد و بهت خیره شد... قهرمانِ «آسان»ها! 🥚😎",
        "پوسته‌ی تخم برق زد و انگار گفت: دمت گرم، ولی یواش‌تر! ✨🥚"
    )

    val EGG_NORMAL_LINES: List<String> = listOf(
        "تخم یه تپشِ آروم و خوشحال زد! 🥚💓",
        "نور گرمی دور پوسته‌ی تخم پیچید... مه فراموشی عقب رفت! ✨🥚",
        "تخم با هر ستاره‌ی خاطره گرم‌تر و درخشان‌تر می‌شه 🌟🥚",
        "یه لرزش مهربون از توی تخم حس می‌شه... ادامه بده! 🥚💫",
        "پوسته‌ی تخم یه برق کوچیک زد؛ انگار کلی ذوق کرده! ✨",
        "تخم آروم توی جعبه‌ی جی ۵ می‌درخشه و بهت لبخند می‌زنه 🥚💛",
        "یه صدای تَقِ کوچولوی شادی از توی تخم اومد! 🥚🎶",
        "تخم توی جعبه‌ی چوبی جا‌به‌جا شد و با شوق گرم‌تر شد 📦✨",
        "هر کارت مثل یک پرتوِ نور به پوسته‌ی تخم می‌تابه 🌟",
        "انگار یکی اون تو از مرور کردنت خیلی کیف کرده! 🥚😊",
        "تخم یه نفسِ راحت کشید و نور طلایی پخش کرد ✨🥚",
        "یه ستاره‌ی کوچولوی دیگه رفت توی دلِ تخم! ⭐🥚",
        "پوسته‌ی تخم صاف و درخشان‌تر از چند دقیقه پیشه 💫",
        "تخم با ریتمِ مرورهای تو آرام می‌رقصه 🥚🎵",
        "گرمای دست‌هات و یادگیریت، تخم رو سرحال کرده 💖🥚",
        "از گوشه‌ی تخم یه درخششِ کوچیکِ امید تابید ✨",
        "تخم حس می‌کنه کم‌کم داره وقتِ بیدار شدنش نزدیک می‌شه 🥚🌅",
        "چه آرامش قشنگی توی جعبه‌ی جی ۵ پیچیده... تخم راضیه 📦💛",
        "تخم یه لرزشِ شاد کرد، مثل وقت‌هایی که خبر خوبی می‌شنوه! 🥚🎉",
        "نورِ ملایمی روی پوسته موج زد؛ کارت بعدی چیه؟ ✨🥚",
        "تخم با هر مرور قوی‌تر می‌شه، ادامه بده دوستِ خوبم 🥚💪",
        "یه تپشِ صمیمی دیگه؛ چیزی که یاد می‌گیری تو ذهنت می‌مونه 💓🥚"
    )

    fun poolKeyFor(species: CreatureSpecies?, isEgg: Boolean, isTease: Boolean): String {
        val prefix = if (isEgg) "egg" else (species?.id ?: CreatureSpecies.SPARK.id)
        val kind = if (isTease) "tease" else "normal"
        return "${prefix}_$kind"
    }

    fun tapPoolKeyFor(species: CreatureSpecies): String = "${species.id}_tap"

    fun sleepyPoolKeyFor(species: CreatureSpecies): String = "${species.id}_sleepy"

    fun teasePoolFor(species: CreatureSpecies?, isEgg: Boolean): List<String> {
        return if (isEgg) {
            EGG_TEASE_LINES
        } else {
            voiceFor(species ?: CreatureSpecies.SPARK).cheekyTeaseLines
        }
    }

    fun normalPoolFor(species: CreatureSpecies?, isEgg: Boolean): List<String> {
        return if (isEgg) {
            EGG_NORMAL_LINES
        } else {
            voiceFor(species ?: CreatureSpecies.SPARK).normalReactionLines
        }
    }

    fun pickFromDeck(
        pool: List<String>,
        deckState: LinePoolState
    ): LinePickResult = LinePoolDeck.pickNext(pool, deckState)

    fun pickRandomLine(pool: List<String>, lastLine: String? = null): String {
        val filtered = pool.filter { it != lastLine }
        return (if (filtered.isNotEmpty()) filtered else pool).random()
    }
}
