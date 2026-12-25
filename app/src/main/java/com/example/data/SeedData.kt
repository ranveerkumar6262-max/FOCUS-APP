package com.example.data

object SeedData {

    fun buildDemoSessions(): List<StudySessionEntity> {
        val list = mutableListOf<StudySessionEntity>()
        // Today's study sessions (total 6h 15m = 375 mins against 10h goal)
        val today = listOf(
            StudySessionEntity(
                subject = NeetSubject.PHYSICS.name,
                topicTag = "Electrostatics PYQs",
                mode = TimerMode.DEEP_FOCUS.name,
                durationMinutes = 110,
                strictModeUsed = true,
                completedAtMillis = DateUtils.millisDaysAgo(0, 7, 45),
                dateKey = DateUtils.dateKeyDaysAgo(0),
            ),
            StudySessionEntity(
                subject = NeetSubject.BOTANY.name,
                topicTag = "NCERT Plant Physiology",
                mode = TimerMode.POMODORO.name,
                durationMinutes = 100,
                strictModeUsed = true,
                completedAtMillis = DateUtils.millisDaysAgo(0, 10, 30),
                dateKey = DateUtils.dateKeyDaysAgo(0),
            ),
            StudySessionEntity(
                subject = NeetSubject.CHEMISTRY.name,
                subBranch = ChemistryBranch.ORGANIC.label,
                topicTag = "Aldehydes & Ketones Reactions",
                mode = TimerMode.DEEP_FOCUS.name,
                durationMinutes = 95,
                strictModeUsed = false,
                completedAtMillis = DateUtils.millisDaysAgo(0, 14, 15),
                dateKey = DateUtils.dateKeyDaysAgo(0),
            ),
            StudySessionEntity(
                subject = NeetSubject.ZOOLOGY.name,
                topicTag = "Human Reproduction Diagrams",
                mode = TimerMode.POMODORO.name,
                durationMinutes = 70,
                strictModeUsed = true,
                completedAtMillis = DateUtils.millisDaysAgo(0, 16, 40),
                dateKey = DateUtils.dateKeyDaysAgo(0),
            ),
        )
        list.addAll(today)

        // Past 29 days of realistic NEET prep data (maintaining a 12-day active streak)
        data class DaySeed(val daysAgo: Int, val phy: Int, val che: Int, val bot: Int, val zoo: Int)
        val pattern = listOf(
            DaySeed(1, 145, 130, 125, 110),
            DaySeed(2, 160, 110, 140, 95),
            DaySeed(3, 120, 150, 115, 105),
            DaySeed(4, 180, 120, 130, 80),
            DaySeed(5, 135, 140, 155, 120),
            DaySeed(6, 150, 90, 145, 130),
            DaySeed(7, 175, 125, 100, 90),
            DaySeed(8, 130, 115, 160, 105),
            DaySeed(9, 140, 135, 120, 85),
            DaySeed(10, 165, 145, 110, 95),
            DaySeed(11, 110, 100, 140, 120),
            DaySeed(12, 150, 120, 130, 75),
            // Gap at day 13 so streak accurately shows 13 days (today + days 1..12)
            DaySeed(14, 120, 90, 110, 60),
            DaySeed(15, 160, 130, 125, 100),
            DaySeed(16, 140, 105, 145, 90),
            DaySeed(17, 180, 120, 115, 85),
            DaySeed(18, 95, 85, 130, 70),
            DaySeed(19, 150, 140, 120, 95),
            DaySeed(20, 165, 115, 135, 105),
            DaySeed(21, 130, 125, 100, 80),
            DaySeed(22, 145, 110, 150, 95),
            DaySeed(23, 120, 135, 115, 65),
            DaySeed(24, 170, 120, 140, 100),
            DaySeed(25, 135, 95, 120, 90),
            DaySeed(26, 160, 130, 110, 85),
            DaySeed(27, 140, 115, 130, 75),
            DaySeed(28, 125, 105, 145, 95),
            DaySeed(29, 155, 120, 115, 80),
        )
        val topics = mapOf(
            NeetSubject.PHYSICS to listOf("Modern Physics PYQs", "Current Electricity", "Ray Optics", "Rotational Motion", "Thermodynamics"),
            NeetSubject.CHEMISTRY to listOf("Equilibrium Numericals", "GOC Mechanisms", "Coordination Compounds", "Chemical Kinetics", "p-Block NCERT"),
            NeetSubject.BOTANY to listOf("Photosynthesis Cycle", "Genetics Pedigree", "Cell Cycle & Division", "Anatomy of Flowering Plants", "Ecology Revision"),
            NeetSubject.ZOOLOGY to listOf("Neural Control", "Excretory Products", "Biotechnology Tools", "Endocrine System", "Animal Kingdom"),
        )
        val chemBranches = ChemistryBranch.entries.map { it.label }

        pattern.forEachIndexed { idx, d ->
            val key = DateUtils.dateKeyDaysAgo(d.daysAgo)
            list.add(
                StudySessionEntity(
                    subject = NeetSubject.PHYSICS.name,
                    topicTag = topics[NeetSubject.PHYSICS]!![idx % 5],
                    mode = if (idx % 2 == 0) TimerMode.DEEP_FOCUS.name else TimerMode.POMODORO.name,
                    durationMinutes = d.phy,
                    strictModeUsed = idx % 3 != 0,
                    completedAtMillis = DateUtils.millisDaysAgo(d.daysAgo, 8, 30),
                    dateKey = key,
                )
            )
            list.add(
                StudySessionEntity(
                    subject = NeetSubject.CHEMISTRY.name,
                    subBranch = chemBranches[idx % chemBranches.size],
                    topicTag = topics[NeetSubject.CHEMISTRY]!![idx % 5],
                    mode = TimerMode.POMODORO.name,
                    durationMinutes = d.che,
                    strictModeUsed = idx % 2 == 0,
                    completedAtMillis = DateUtils.millisDaysAgo(d.daysAgo, 12, 15),
                    dateKey = key,
                )
            )
            list.add(
                StudySessionEntity(
                    subject = NeetSubject.BOTANY.name,
                    topicTag = topics[NeetSubject.BOTANY]!![idx % 5],
                    mode = TimerMode.DEEP_FOCUS.name,
                    durationMinutes = d.bot,
                    strictModeUsed = true,
                    completedAtMillis = DateUtils.millisDaysAgo(d.daysAgo, 15, 45),
                    dateKey = key,
                )
            )
            list.add(
                StudySessionEntity(
                    subject = NeetSubject.ZOOLOGY.name,
                    topicTag = topics[NeetSubject.ZOOLOGY]!![idx % 5],
                    mode = if (idx % 3 == 0) TimerMode.STOPWATCH.name else TimerMode.POMODORO.name,
                    durationMinutes = d.zoo,
                    strictModeUsed = idx % 4 != 0,
                    completedAtMillis = DateUtils.millisDaysAgo(d.daysAgo, 19, 20),
                    dateKey = key,
                )
            )
        }
        return list
    }

    fun buildDefaultTasks(): List<StudyTaskEntity> = listOf(
        StudyTaskEntity(
            title = "Solve 50 MCQs of Thermodynamics",
            subject = NeetSubject.PHYSICS.name,
            isCompleted = false,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 0),
        ),
        StudyTaskEntity(
            title = "Revise NCERT Biology Ch. 13 (Photosynthesis)",
            subject = NeetSubject.BOTANY.name,
            isCompleted = true,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 5),
            completedAtMillis = DateUtils.millisDaysAgo(0, 10, 25),
        ),
        StudyTaskEntity(
            title = "Named Reactions flashcards — Organic Chem",
            subject = NeetSubject.CHEMISTRY.name,
            subBranch = ChemistryBranch.ORGANIC.label,
            isCompleted = false,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 10),
        ),
        StudyTaskEntity(
            title = "Practice 30 PYQs of Human Reproduction",
            subject = NeetSubject.ZOOLOGY.name,
            isCompleted = true,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 15),
            completedAtMillis = DateUtils.millisDaysAgo(0, 16, 40),
        ),
        StudyTaskEntity(
            title = "Formula sheet recap: Electrostatics & Gauss Law",
            subject = NeetSubject.PHYSICS.name,
            isCompleted = false,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 20),
        ),
        StudyTaskEntity(
            title = "p-Block trend exceptions quick test",
            subject = NeetSubject.CHEMISTRY.name,
            subBranch = ChemistryBranch.INORGANIC.label,
            isCompleted = false,
            createdAtMillis = DateUtils.millisDaysAgo(0, 7, 25),
        ),
    )

    fun buildDefaultAppRules(): List<AppRuleEntity> = listOf(
        // Social Media
        AppRuleEntity(packageName = "com.instagram.android", appName = "Instagram", category = AppCategory.SOCIAL_MEDIA.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.google.android.youtube", appName = "YouTube Shorts", category = AppCategory.SOCIAL_MEDIA.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.snapchat.android", appName = "Snapchat", category = AppCategory.SOCIAL_MEDIA.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.twitter.android", appName = "X (Twitter)", category = AppCategory.SOCIAL_MEDIA.name, isBlocked = true, isAllowlisted = false),
        // Games
        AppRuleEntity(packageName = "com.pubg.imobile", appName = "BGMI", category = AppCategory.GAMES.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.dts.freefiremax", appName = "Free Fire MAX", category = AppCategory.GAMES.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.supercell.clashroyale", appName = "Clash Royale", category = AppCategory.GAMES.name, isBlocked = false, isAllowlisted = false),
        // Entertainment
        AppRuleEntity(packageName = "com.netflix.mediaclient", appName = "Netflix", category = AppCategory.ENTERTAINMENT.name, isBlocked = true, isAllowlisted = false),
        AppRuleEntity(packageName = "com.amazon.avod", appName = "Prime Video", category = AppCategory.ENTERTAINMENT.name, isBlocked = false, isAllowlisted = false),
        AppRuleEntity(packageName = "com.reddit.frontpage", appName = "Reddit", category = AppCategory.ENTERTAINMENT.name, isBlocked = true, isAllowlisted = false),
        // Essential Study Allowlist
        AppRuleEntity(packageName = "xyz.penpencil.physicswala", appName = "PW (Physics Wallah)", category = AppCategory.STUDY_ALLOWLIST.name, isBlocked = false, isAllowlisted = true),
        AppRuleEntity(packageName = "org.telegram.messenger", appName = "Telegram (Notes)", category = AppCategory.STUDY_ALLOWLIST.name, isBlocked = false, isAllowlisted = true),
        AppRuleEntity(packageName = "com.adobe.reader", appName = "PDF Reader", category = AppCategory.STUDY_ALLOWLIST.name, isBlocked = false, isAllowlisted = true),
        AppRuleEntity(packageName = "com.google.android.calculator", appName = "Calculator", category = AppCategory.STUDY_ALLOWLIST.name, isBlocked = false, isAllowlisted = true),
        AppRuleEntity(packageName = "nic.ncert.ebooks", appName = "NCERT eBook", category = AppCategory.STUDY_ALLOWLIST.name, isBlocked = false, isAllowlisted = true),
    )

    fun buildDefaultSchedules(): List<BlockScheduleEntity> = listOf(
        BlockScheduleEntity(
            label = "Morning Deep Work",
            startMinutesOfDay = 6 * 60, // 6:00 AM
            endMinutesOfDay = 13 * 60, // 1:00 PM
            isEnabled = true,
        ),
        BlockScheduleEntity(
            label = "Afternoon PYQ Sprint",
            startMinutesOfDay = 15 * 60, // 3:00 PM
            endMinutesOfDay = 18 * 60, // 6:00 PM
            isEnabled = true,
        ),
        BlockScheduleEntity(
            label = "Night Revision Shield",
            startMinutesOfDay = 20 * 60 + 30, // 8:30 PM
            endMinutesOfDay = 23 * 60, // 11:00 PM
            isEnabled = false,
        ),
    )

    fun buildDemoDistractionLogs(): List<DistractionLogEntity> = listOf(
        DistractionLogEntity(appName = "Instagram", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(0, 9, 18), dateKey = DateUtils.dateKeyDaysAgo(0), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "YouTube Shorts", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(0, 11, 4), dateKey = DateUtils.dateKeyDaysAgo(0), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "Instagram", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(0, 15, 22), dateKey = DateUtils.dateKeyDaysAgo(0), wasDuringStrictMode = false),
        DistractionLogEntity(appName = "BGMI", category = AppCategory.GAMES.name, attemptedAtMillis = DateUtils.millisDaysAgo(1, 14, 10), dateKey = DateUtils.dateKeyDaysAgo(1), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "Snapchat", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(1, 18, 5), dateKey = DateUtils.dateKeyDaysAgo(1), wasDuringStrictMode = false),
        DistractionLogEntity(appName = "Reddit", category = AppCategory.ENTERTAINMENT.name, attemptedAtMillis = DateUtils.millisDaysAgo(2, 10, 42), dateKey = DateUtils.dateKeyDaysAgo(2), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "YouTube Shorts", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(2, 21, 15), dateKey = DateUtils.dateKeyDaysAgo(2), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "Instagram", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(3, 16, 30), dateKey = DateUtils.dateKeyDaysAgo(3), wasDuringStrictMode = true),
        DistractionLogEntity(appName = "Netflix", category = AppCategory.ENTERTAINMENT.name, attemptedAtMillis = DateUtils.millisDaysAgo(4, 22, 8), dateKey = DateUtils.dateKeyDaysAgo(4), wasDuringStrictMode = false),
        DistractionLogEntity(appName = "YouTube Shorts", category = AppCategory.SOCIAL_MEDIA.name, attemptedAtMillis = DateUtils.millisDaysAgo(5, 8, 55), dateKey = DateUtils.dateKeyDaysAgo(5), wasDuringStrictMode = true),
    )

    fun buildDefaultSyllabus(): List<SyllabusChapterEntity> = listOf(
        // Physics
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 11", chapterName = "Kinematics & Laws of Motion", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 11", chapterName = "Work, Energy & Power", weightage = "Core", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 11", chapterName = "Thermodynamics & KTG", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 11", chapterName = "Rotational Motion", weightage = "High", status = ChapterStatus.NOT_STARTED.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 12", chapterName = "Electrostatics & Capacitance", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 12", chapterName = "Current Electricity", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 12", chapterName = "Ray & Wave Optics", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.PHYSICS.name, subBranch = "Class 12", chapterName = "Modern Physics & Semiconductors", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        // Chemistry
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Physical", chapterName = "Chemical Equilibrium", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Physical", chapterName = "Electrochemistry & Kinetics", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Physical", chapterName = "Solutions & Thermodynamics", weightage = "Core", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Organic", chapterName = "General Organic Chemistry (GOC)", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Organic", chapterName = "Aldehydes, Ketones & Acids", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Organic", chapterName = "Biomolecules & Amines", weightage = "Medium", status = ChapterStatus.NOT_STARTED.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Inorganic", chapterName = "Coordination Compounds", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.CHEMISTRY.name, subBranch = "Inorganic", chapterName = "p-Block & d/f-Block Elements", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        // Botany
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 11", chapterName = "Cell: The Unit of Life & Division", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 11", chapterName = "Photosynthesis in Higher Plants", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 11", chapterName = "Morphology & Anatomy of Plants", weightage = "Core", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 12", chapterName = "Molecular Basis of Inheritance", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 12", chapterName = "Principles of Inheritance", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.BOTANY.name, subBranch = "Class 12", chapterName = "Ecology & Biodiversity", weightage = "Medium", status = ChapterStatus.IN_PROGRESS.name),
        // Zoology
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 11", chapterName = "Human Physiology — Breathing & Fluids", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 11", chapterName = "Neural Control & Endocrine System", weightage = "High", status = ChapterStatus.IN_PROGRESS.name),
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 11", chapterName = "Animal Kingdom", weightage = "Core", status = ChapterStatus.NOT_STARTED.name),
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 12", chapterName = "Human Reproduction", weightage = "High", status = ChapterStatus.PYQS_DONE.name),
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 12", chapterName = "Biotechnology: Principles & Apps", weightage = "High", status = ChapterStatus.REVISED.name),
        SyllabusChapterEntity(subject = NeetSubject.ZOOLOGY.name, subBranch = "Class 12", chapterName = "Human Health & Disease", weightage = "Medium", status = ChapterStatus.IN_PROGRESS.name),
    )
}
