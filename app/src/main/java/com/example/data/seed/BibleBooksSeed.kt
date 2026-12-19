package com.example.data.seed

import com.example.data.model.BibleBook
import com.example.data.model.Testament

object BibleBooksSeed {
  val allBooks: List<BibleBook> = listOf(
    // Old Testament (39 books)
    BibleBook(1, "ఆదికాండము", "Genesis", "ఆది", Testament.OLD, 50, listOf(1), "ధర్మశాస్త్రము"),
    BibleBook(2, "నిర్గమకాండము", "Exodus", "నిర్గ", Testament.OLD, 40, emptyList(), "ధర్మశాస్త్రము"),
    BibleBook(3, "లేవీయకాండము", "Leviticus", "లేవీ", Testament.OLD, 27, emptyList(), "ధర్మశాస్త్రము"),
    BibleBook(4, "సంఖ్యాకాండము", "Numbers", "సంఖ్యా", Testament.OLD, 36, emptyList(), "ధర్మశాస్త్రము"),
    BibleBook(5, "ద్వితీయోపదేశకాండము", "Deuteronomy", "ద్వితీ", Testament.OLD, 34, emptyList(), "ధర్మశాస్త్రము"),
    BibleBook(6, "యెహోషువ", "Joshua", "యెహో", Testament.OLD, 24, emptyList(), "చరిత్ర"),
    BibleBook(7, "న్యాయాధిపతులు", "Judges", "న్యాయ", Testament.OLD, 21, emptyList(), "చరిత్ర"),
    BibleBook(8, "రూతు", "Ruth", "రూతు", Testament.OLD, 4, emptyList(), "చరిత్ర"),
    BibleBook(9, "1 సమూయేలు", "1 Samuel", "1 సమూ", Testament.OLD, 31, emptyList(), "చరిత్ర"),
    BibleBook(10, "2 సమూయేలు", "2 Samuel", "2 సమూ", Testament.OLD, 24, emptyList(), "చరిత్ర"),
    BibleBook(11, "1 రాజులు", "1 Kings", "1 రాజు", Testament.OLD, 22, emptyList(), "చరిత్ర"),
    BibleBook(12, "2 రాజులు", "2 Kings", "2 రాజు", Testament.OLD, 25, emptyList(), "చరిత్ర"),
    BibleBook(13, "1 దినవృత్తాంతములు", "1 Chronicles", "1 దిన", Testament.OLD, 29, emptyList(), "చరిత్ర"),
    BibleBook(14, "2 దినవృత్తాంతములు", "2 Chronicles", "2 దిన", Testament.OLD, 36, emptyList(), "చరిత్ర"),
    BibleBook(15, "ఎజ్రా", "Ezra", "ఎజ్రా", Testament.OLD, 10, emptyList(), "చరిత్ర"),
    BibleBook(16, "నెహెమ్యా", "Nehemiah", "నెహె", Testament.OLD, 13, emptyList(), "చరిత్ర"),
    BibleBook(17, "ఎస్తేరు", "Esther", "ఎస్తే", Testament.OLD, 10, emptyList(), "చరిత్ర"),
    BibleBook(18, "యోబు", "Job", "యోబు", Testament.OLD, 42, emptyList(), "కావ్య గ్రంథములు"),
    BibleBook(19, "కీర్తనలు", "Psalms", "కీర్త", Testament.OLD, 150, listOf(1, 23, 27, 46, 91, 100, 121, 150), "కావ్య గ్రంథములు"),
    BibleBook(20, "సామెతలు", "Proverbs", "సామె", Testament.OLD, 31, listOf(3), "కావ్య గ్రంథములు"),
    BibleBook(21, "ప్రసంగి", "Ecclesiastes", "ప్రసం", Testament.OLD, 12, emptyList(), "కావ్య గ్రంథములు"),
    BibleBook(22, "పరమగీతము", "Song of Solomon", "పరమ", Testament.OLD, 8, emptyList(), "కావ్య గ్రంథములు"),
    BibleBook(23, "యెషయా", "Isaiah", "యెష", Testament.OLD, 66, listOf(40, 53), "పెద్ద ప్రవక్తలు"),
    BibleBook(24, "యిర్మీయా", "Jeremiah", "యిర్మీ", Testament.OLD, 52, emptyList(), "పెద్ద ప్రవక్తలు"),
    BibleBook(25, "విలాపవాక్యములు", "Lamentations", "విలాప", Testament.OLD, 5, emptyList(), "పెద్ద ప్రవక్తలు"),
    BibleBook(26, "యెహెజ్కేలు", "Ezekiel", "యెహె", Testament.OLD, 48, emptyList(), "పెద్ద ప్రవక్తలు"),
    BibleBook(27, "దానియేలు", "Daniel", "దాని", Testament.OLD, 12, emptyList(), "పెద్ద ప్రవక్తలు"),
    BibleBook(28, "హోషేయ", "Hosea", "హోషే", Testament.OLD, 14, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(29, "యోవేలు", "Joel", "యోవే", Testament.OLD, 3, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(30, "ఆమోసు", "Amos", "ఆమో", Testament.OLD, 9, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(31, "ఓబద్యా", "Obadiah", "ఓబ", Testament.OLD, 1, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(32, "యోనా", "Jonah", "యోనా", Testament.OLD, 4, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(33, "మీకా", "Micah", "మీకా", Testament.OLD, 7, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(34, "నహూము", "Nahum", "నహూ", Testament.OLD, 3, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(35, "హబక్కూకు", "Habakkuk", "హబ", Testament.OLD, 3, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(36, "జెఫన్యా", "Zephaniah", "జెఫ", Testament.OLD, 3, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(37, "హగ్గయి", "Haggai", "హగ్గ", Testament.OLD, 2, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(38, "జెకర్యా", "Zechariah", "జెక", Testament.OLD, 14, emptyList(), "చిన్న ప్రవక్తలు"),
    BibleBook(39, "మలాకీ", "Malachi", "మలా", Testament.OLD, 4, emptyList(), "చిన్న ప్రవక్తలు"),

    // New Testament (27 books)
    BibleBook(40, "మత్తయి", "Matthew", "మత్త", Testament.NEW, 28, listOf(5, 6, 28), "సువార్తలు"),
    BibleBook(41, "మార్కు", "Mark", "మార్కు", Testament.NEW, 16, emptyList(), "సువార్తలు"),
    BibleBook(42, "లూకా", "Luke", "లూకా", Testament.NEW, 24, emptyList(), "సువార్తలు"),
    BibleBook(43, "యోహాను", "John", "యోహా", Testament.NEW, 21, listOf(1, 3, 14), "సువార్తలు"),
    BibleBook(44, "అపొస్తలుల కార్యములు", "Acts", "అపొ", Testament.NEW, 28, emptyList(), "చరిత్ర"),
    BibleBook(45, "రోమీయులకు", "Romans", "రోమా", Testament.NEW, 16, listOf(8), "పౌలు పత్రికలు"),
    BibleBook(46, "1 కొరింథీయులకు", "1 Corinthians", "1 కొరిం", Testament.NEW, 16, listOf(13), "పౌలు పత్రికలు"),
    BibleBook(47, "2 కొరింథీయులకు", "2 Corinthians", "2 కొరిం", Testament.NEW, 13, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(48, "గలతీయులకు", "Galatians", "గల", Testament.NEW, 6, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(49, "ఎఫెసీయులకు", "Ephesians", "ఎఫె", Testament.NEW, 6, listOf(6), "పౌలు పత్రికలు"),
    BibleBook(50, "ఫిలిప్పీయులకు", "Philippians", "ఫిలి", Testament.NEW, 4, listOf(4), "పౌలు పత్రికలు"),
    BibleBook(51, "కొలొస్సయులకు", "Colossians", "కొలొ", Testament.NEW, 4, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(52, "1 థెస్సలొనీకయులకు", "1 Thessalonians", "1 థెస్స", Testament.NEW, 5, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(53, "2 థెస్సలొనీకయులకు", "2 Thessalonians", "2 థెస్స", Testament.NEW, 3, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(54, "1 తిమోతికి", "1 Timothy", "1 తిమో", Testament.NEW, 6, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(55, "2 తిమోతికి", "2 Timothy", "2 తిమో", Testament.NEW, 4, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(56, "తీతుకు", "Titus", "తీతు", Testament.NEW, 3, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(57, "ఫిలేమోనుకు", "Philemon", "ఫిలే", Testament.NEW, 1, emptyList(), "పౌలు పత్రికలు"),
    BibleBook(58, "హెబ్రీయులకు", "Hebrews", "హెబ్రీ", Testament.NEW, 13, listOf(11), "సాధారణ పత్రికలు"),
    BibleBook(59, "యాకోబు", "James", "యాకో", Testament.NEW, 5, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(60, "1 పేతురు", "1 Peter", "1 పేతు", Testament.NEW, 5, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(61, "2 పేతురు", "2 Peter", "2 పేతు", Testament.NEW, 3, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(62, "1 యోహాను", "1 John", "1 యోహా", Testament.NEW, 5, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(63, "2 యోహాను", "2 John", "2 యోహా", Testament.NEW, 1, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(64, "3 యోహాను", "3 John", "3 యోహా", Testament.NEW, 1, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(65, "యూదా", "Jude", "యూదా", Testament.NEW, 1, emptyList(), "సాధారణ పత్రికలు"),
    BibleBook(66, "ప్రకటన గ్రంథము", "Revelation", "ప్రక", Testament.NEW, 22, listOf(21), "ప్రవచనము"),
  )

  private val bookMap = allBooks.associateBy { it.id }

  fun getBookById(id: Int): BibleBook = bookMap[id] ?: allBooks.first { it.id == 19 }

  val offlineBooks: List<BibleBook>
    get() = allBooks.filter { it.hasOfflineContent }

  val availableChapterPairs: List<Pair<Int, Int>>
    get() = offlineBooks.flatMap { book -> book.availableChapters.map { book.id to it } }

  fun nextAvailableChapter(bookId: Int, chapter: Int): Pair<Int, Int>? {
    val pairs = availableChapterPairs
    val idx = pairs.indexOf(bookId to chapter)
    return if (idx >= 0 && idx + 1 < pairs.size) pairs[idx + 1] else null
  }

  fun prevAvailableChapter(bookId: Int, chapter: Int): Pair<Int, Int>? {
    val pairs = availableChapterPairs
    val idx = pairs.indexOf(bookId to chapter)
    return if (idx > 0) pairs[idx - 1] else null
  }
}
