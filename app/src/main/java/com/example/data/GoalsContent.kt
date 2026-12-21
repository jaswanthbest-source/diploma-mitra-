package com.example.data

enum class JobGroup(val label: String, val tenglishSubtitle: String) {
  PRIVATE_IT(
    label = "Private IT Jobs",
    tenglishSubtitle = "Fast entry roles — skills chupisthe fresher ga easy ga crack cheyochu!",
  ),
  GOVT(
    label = "Government Jobs",
    tenglishSubtitle = "Stable life & respect — syllabus plan tho daily 1 hr practice chalu.",
  ),
}

enum class SkillStatus(val key: String, val label: String) {
  NOT_STARTED("NOT_STARTED", "Not Started"),
  LEARNING("LEARNING", "Learning"),
  COMPLETED("COMPLETED", "Completed");

  fun next(): SkillStatus =
    when (this) {
      NOT_STARTED -> LEARNING
      LEARNING -> COMPLETED
      COMPLETED -> NOT_STARTED
    }

  companion object {
    fun fromKey(key: String): SkillStatus =
      entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: NOT_STARTED
  }
}

data class GoalLearningLink(
  val title: String,
  val platform: String,
  val url: String,
)

data class JobOpportunity(
  val id: String,
  val title: String,
  val group: JobGroup,
  val taglineTenglish: String,
  val salaryRangeIndia: String,
  val eligibilityAndExamPattern: List<String>,
  val preparationRoadmap: List<String>,
  val freeLinks: List<GoalLearningLink>,
  val sampleInterviewQuestions: List<String>,
  val resumeTips: List<String>,
  val requiredSkillIds: List<String>,
)

data class RequiredSkill(
  val id: String,
  val name: String,
  val category: String,
  val timeline: String,
  val whyTenglish: String,
  val topicMilestones: List<String>,
  val starterUrl: String,
  val starterLabel: String,
  val linkedJobIds: List<String>,
)

object GoalsCatalog {
  const val SKILL_HTML = "skill_html"
  const val SKILL_CSS = "skill_css"
  const val SKILL_JAVA = "skill_java"
  const val SKILL_PYTHON = "skill_python"
  const val SKILL_SQL = "skill_sql"
  const val SKILL_GIT = "skill_git"
  const val SKILL_EXCEL = "skill_excel"
  const val SKILL_NETWORKING = "skill_networking"
  const val SKILL_EXCEL_TYPING = "skill_excel_typing"
  const val SKILL_APTITUDE = "skill_aptitude"

  val JOBS: List<JobOpportunity> =
    listOf(
      JobOpportunity(
        id = "job_jr_web_dev",
        title = "Junior Web Developer",
        group = JobGroup.PRIVATE_IT,
        taglineTenglish = "Websites & web apps build chese role — creativity + coding combo!",
        salaryRangeIndia = "₹2.4 LPA – ₹5.5 LPA (Fresher in Hyderabad / Vizag / Bengaluru)",
        eligibilityAndExamPattern =
          listOf(
            "Diploma in CME / CSE / IT (or B.Tech after ECET). Marks kante real projects chustharu.",
            "Round 1: Online MCQ / basic HTML, CSS & SQL coding test.",
            "Round 2: Live task — responsive card, form, or small CRUD page build.",
            "Round 3: Technical + HR chat (project walkthrough & team fit).",
          ),
        preparationRoadmap =
          listOf(
            "Weeks 1–2: HTML tags, forms, tables & semantic structure complete cheyyi.",
            "Weeks 3–4: CSS Flexbox, Grid & mobile-responsive design practice cheyyi.",
            "Weeks 5–6: Git + GitHub lo 3 clean mini-projects push cheyyi.",
            "Weeks 7–8: Basic SQL queries + Java or Python backend basics add chesi resume ready cheyyi.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("MDN Web Docs (HTML & CSS)", "MDN", "https://developer.mozilla.org/en-US/docs/Learn"),
            GoalLearningLink("Responsive Web Design", "freeCodeCamp", "https://www.freecodecamp.org/learn/2022/responsive-web-design/"),
            GoalLearningLink("Git & GitHub Crash Course", "GitHub Skills", "https://skills.github.com/"),
          ),
        sampleInterviewQuestions =
          listOf(
            "Difference between block elements (<div>) and inline elements (<span>)?",
            "How do Flexbox and CSS Grid differ when building layouts?",
            "What happens after you push code with git add, commit, and push?",
            "Explain one project you built from scratch and one bug you fixed.",
          ),
        resumeTips =
          listOf(
            "Put live GitHub links for 2–3 mobile-friendly websites at the top.",
            "Mention exact stack tags: HTML5, CSS3, Git, SQL, Java/Python.",
            "Keep resume strictly 1 page with clean spacing and zero spelling mistakes.",
          ),
        requiredSkillIds = listOf(SKILL_HTML, SKILL_CSS, SKILL_GIT, SKILL_SQL, SKILL_JAVA, SKILL_PYTHON),
      ),
      JobOpportunity(
        id = "job_network_tech",
        title = "Network Technician",
        group = JobGroup.PRIVATE_IT,
        taglineTenglish = "Offices, colleges & ISPs lo Wi-Fi, routers, cables & servers maintain chese hands-on role.",
        salaryRangeIndia = "₹2.0 LPA – ₹4.2 LPA (Fresher; grows fast with CCNA / cloud)",
        eligibilityAndExamPattern =
          listOf(
            "Diploma in CME / ECE / IT. Practical labs interest unna vallaki super fit!",
            "Round 1: Basic networking MCQs (IP, OSI layers, TCP/UDP, cables).",
            "Round 2: Practical troubleshooting (ping, ipconfig, DNS, router setup).",
            "Round 3: Shift/on-site readiness & customer communication check.",
          ),
        preparationRoadmap =
          listOf(
            "Weeks 1–2: OSI & TCP/IP 7-layer models + IPv4 subnetting basics.",
            "Weeks 3–4: Router/Switch ports, crimping, VLANs & Wi-Fi security.",
            "Weeks 5–6: Windows/Linux commands (ping, tracert, nslookup, netstat).",
            "Weeks 7–8: Basic SQL logging + Python automation script for ping checks.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("Networking Basics Course", "Cisco Skills for All", "https://skillsforall.com/"),
            GoalLearningLink("Computer Networking Notes", "GeeksforGeeks", "https://www.geeksforgeeks.org/computer-network-tutorials/"),
          ),
        sampleInterviewQuestions =
          listOf(
            "Explain TCP vs UDP with one real-life example each.",
            "A PC shows 'No Internet' — what 4 steps do you check first?",
            "What is the difference between a hub, switch, and router?",
            "What are DNS and DHCP in simple words?",
          ),
        resumeTips =
          listOf(
            "Highlight hands-on college lab work (LAN setup, Packet Tracer, crimping).",
            "List protocols you know: IPv4, HTTP/S, DNS, DHCP, SSH, TCP/UDP.",
            "Mention readiness for on-site support and troubleshooting.",
          ),
        requiredSkillIds = listOf(SKILL_NETWORKING, SKILL_PYTHON, SKILL_SQL, SKILL_EXCEL),
      ),
      JobOpportunity(
        id = "job_data_entry",
        title = "Data Entry Operator",
        group = JobGroup.PRIVATE_IT,
        taglineTenglish = "Office computer job with low stress — speed, accuracy & Excel skills unte fast hiring!",
        salaryRangeIndia = "₹1.8 LPA – ₹3.0 LPA (Fresher in offices, hospitals, banks, BPOs)",
        eligibilityAndExamPattern =
          listOf(
            "Diploma / Inter / Any graduate with basic computer knowledge.",
            "Round 1: Typing speed test (aim 30–40 WPM with 95%+ accuracy).",
            "Round 2: MS Excel practical task (tables, sorting, basic formulas).",
            "Round 3: Simple HR interview checking reliability & attention to detail.",
          ),
        preparationRoadmap =
          listOf(
            "Weeks 1–2: Daily 15 mins typing practice (focus on accuracy first, then speed).",
            "Weeks 3–4: Excel basics — SUM, AVERAGE, COUNT, IF, sorting & filters.",
            "Weeks 5–6: Keyboard shortcuts (Ctrl+C/V/Z/F/Shift+Arrow) & data validation.",
            "Weeks 7–8: Learn basic SQL SELECT queries to upgrade into MIS / Data roles.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("Free Typing Speed Trainer", "TypingClub", "https://www.typingclub.com/"),
            GoalLearningLink("Excel Basics & Formulas", "Microsoft Support", "https://support.microsoft.com/excel"),
          ),
        sampleInterviewQuestions =
          listOf(
            "How do you double-check 500 entered rows without missing errors?",
            "Name 5 Excel shortcuts you use daily to save time.",
            "How do you remove duplicate entries quickly in Excel?",
            "What is your current typing speed (WPM) and accuracy %?",
          ),
        resumeTips =
          listOf(
            "Put your verified WPM typing speed & accuracy right under your name.",
            "List MS Excel, Google Sheets, Data Cleaning, and Basic SQL.",
            "Show reliability: attendance, lab record accuracy, or club volunteer work.",
          ),
        requiredSkillIds = listOf(SKILL_EXCEL, SKILL_EXCEL_TYPING, SKILL_SQL),
      ),
      JobOpportunity(
        id = "job_data_analytics",
        title = "Data Analytics (Junior)",
        group = JobGroup.PRIVATE_IT,
        taglineTenglish = "Numbers lo stories kanipetti companies ki smart decisions cheppe high-growth career!",
        salaryRangeIndia = "₹3.0 LPA – ₹6.5 LPA (Fresher / Trainee Analyst)",
        eligibilityAndExamPattern =
          listOf(
            "Diploma + strong portfolio (or B.Tech/Degree). SQL + Excel + Python combo key!",
            "Round 1: SQL query test (JOINs, GROUP BY) + Aptitude & Excel MCQs.",
            "Round 2: Case task — clean a messy CSV sheet and summarize 3 insights.",
            "Round 3: Technical interview explaining charts & business thinking.",
          ),
        preparationRoadmap =
          listOf(
            "Weeks 1–2: Excel formulas (VLOOKUP/XLOOKUP, Pivot Tables, Charts).",
            "Weeks 3–4: SQL Beginner → Advanced (JOINs, GROUP BY, subqueries, views).",
            "Weeks 5–6: Python basics + data cleaning concepts (lists, dicts, CSV).",
            "Weeks 7–8: Build 2 mini dashboards (student marks / sales analysis) & push to Git.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("Interactive SQL Lessons", "SQLBolt", "https://sqlbolt.com/"),
            GoalLearningLink("Python for Everybody", "freeCodeCamp", "https://www.freecodecamp.org/learn/scientific-computing-with-python/"),
            GoalLearningLink("Excel Pivot Tables Guide", "Microsoft", "https://support.microsoft.com/excel"),
          ),
        sampleInterviewQuestions =
          listOf(
            "Difference between INNER JOIN and LEFT JOIN in SQL?",
            "When do you use WHERE vs HAVING clause?",
            "How do you handle blank or duplicate rows before making a report?",
            "Explain one insight you found from a dataset you practiced on.",
          ),
        resumeTips =
          listOf(
            "Show numbers: 'Analyzed 1,000+ sales rows using Excel Pivot & SQL.'",
            "Highlight SQL, Excel (Pivot/VLOOKUP), Python, and GitHub portfolio links.",
            "Keep charts screenshots linked via GitHub README.",
          ),
        requiredSkillIds = listOf(SKILL_SQL, SKILL_EXCEL, SKILL_EXCEL_TYPING, SKILL_PYTHON, SKILL_GIT, SKILL_APTITUDE),
      ),
      JobOpportunity(
        id = "job_ssc_je",
        title = "SSC JE (Junior Engineer)",
        group = JobGroup.GOVT,
        taglineTenglish = "Central Govt engineering job — diploma vallaki super prestige & long-term security!",
        salaryRangeIndia = "₹4.5 LPA – ₹6.5 LPA (Level 6 Pay Matrix + DA/HRA allowances)",
        eligibilityAndExamPattern =
          listOf(
            "Eligibility: 3-year Diploma in relevant branch (check annual SSC JE notification for exact post-wise branch rules — CS/IT roles are rarer than Civil/EE/ME, so also watch SSC CGL/CHSL & NIC!).",
            "Paper 1 (CBT, 200 Marks, 2 hrs): General Intelligence & Reasoning (50), General Awareness (50), Engineering Core (100). Negative marking: 0.25.",
            "Paper 2 (CBT, 300 Marks, 2 hrs): Branch-specific technical objective questions. Negative marking: 1 mark.",
          ),
        preparationRoadmap =
          listOf(
            "Months 1–2: Daily 45 mins Aptitude & Reasoning + previous year papers.",
            "Months 3–4: Revise core fundamentals (Networks, DBMS/SQL, OS, Digital Electronics).",
            "Months 5–6: Weekly full-length CBT mock tests — work on speed & accuracy.",
            "Ongoing: Track official ssc.gov.in notifications for JE & IT/Data posts.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("SSC Official Portal", "SSC India", "https://ssc.gov.in/"),
            GoalLearningLink("Quantitative Aptitude Prep", "IndiaBIX", "https://www.indiabix.com/aptitude/questions-and-answers/"),
          ),
        sampleInterviewQuestions =
          listOf(
            "No interview round! Final selection is 100% based on CBT Paper 1 + Paper 2 marks.",
            "Always practice time management: Reasoning 35 min, GA 20 min, Technical 65 min.",
            "Double-check original diploma certificates & caste/EWS proofs before DV.",
          ),
        resumeTips =
          listOf(
            "No corporate resume needed — keep AP SBTET provisional, marks memos & ID ready.",
            "Start saving PDF copies of certificates in Google Drive early.",
            "Maintain a neat error-notebook of wrong mock-test questions.",
          ),
        requiredSkillIds = listOf(SKILL_APTITUDE, SKILL_NETWORKING, SKILL_SQL, SKILL_EXCEL),
      ),
      JobOpportunity(
        id = "job_rrb",
        title = "RRB (JE / Technician / NTPC)",
        group = JobGroup.GOVT,
        taglineTenglish = "Indian Railways jobs — diploma students ki huge vacancies & amazing benefits!",
        salaryRangeIndia = "₹3.5 LPA – ₹6.2 LPA (Level 2–6 Pay + Railway Pass & Medical)",
        eligibilityAndExamPattern =
          listOf(
            "Eligibility: Diploma in Engineering (CME/IT/CSE eligible for RRB JE IT & various Technician/NTPC posts per official CEN notification).",
            "CBT 1 (100 Marks, 90 min): Maths (30), Reasoning (25), General Awareness (15), General Science (30). Negative marking: 1/3.",
            "CBT 2 (150 Marks, 120 min): GA (15), Physics/Chem (15), Computers & Applications (10), Environment (10), Technical Core (100).",
            "Followed by Document Verification (DV) and Medical exam.",
          ),
        preparationRoadmap =
          listOf(
            "Months 1–2: Strong Maths & Reasoning shortcuts (Percentages, Ratios, Trains, Series).",
            "Months 3–4: CBT 2 Computers section — OS, DBMS/SQL, Networking, HTML, Python/Java basics.",
            "Months 5–6: Solve last 5 years RRB CBT papers with strict 90-min timer.",
            "Check rrbapply.gov.in regularly so you never miss application dates.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("RRB Official Application Portal", "Indian Railways", "https://www.rrbapply.gov.in/"),
            GoalLearningLink("Reasoning & Maths Practice", "IndiaBIX", "https://www.indiabix.com/"),
          ),
        sampleInterviewQuestions =
          listOf(
            "No interview for RRB JE / Technician / NTPC — selection is strictly CBT + DV/Medical.",
            "Focus heavily on negative marking control (skip wild guesses).",
            "Computer Fundamentals & Networking questions are easy scoring marks for CME students!",
          ),
        resumeTips =
          listOf(
            "Keep Aadhaar, 10th memo, AP SBTET Diploma OD/Provisional ready for DV.",
            "Track zone-wise vacancy counts before submitting your form.",
            "Practice typing test too if applying for NTPC clerk/typist posts.",
          ),
        requiredSkillIds = listOf(SKILL_APTITUDE, SKILL_NETWORKING, SKILL_SQL, SKILL_HTML, SKILL_JAVA, SKILL_EXCEL_TYPING),
      ),
      JobOpportunity(
        id = "job_state_it",
        title = "State IT Development (APPSC / APTS)",
        group = JobGroup.GOVT,
        taglineTenglish = "AP State govt portals, Sachivalayam & e-governance apps build/support chese roles!",
        salaryRangeIndia = "₹3.0 LPA – ₹5.8 LPA (Varies by APPSC / APTS / Contract IT Officer post)",
        eligibilityAndExamPattern =
          listOf(
            "Eligibility: Diploma in CME/IT/CSE (many APTS/Ward/Village Digital Assistant & junior IT posts accept Diploma; higher Developer posts may require B.Tech/MCA via ECET).",
            "Selection: Screening/CBT Exam covering General Studies, Mental Ability, AP Economy/History + Computer Core (Networking, DBMS, Web, Python/Java).",
            "Contract / Outsourcing IT Dev roles (APTS/APCFSS) also take practical coding & SQL tests.",
          ),
        preparationRoadmap =
          listOf(
            "Step 1: Build rock-solid Web + SQL + Java/Python basics (helps both Govt & Pvt).",
            "Step 2: Practice Aptitude, Reasoning & MS Excel / Office productivity daily.",
            "Step 3: Master Networking basics & cyber safety (critical for e-governance support).",
            "Step 4: Keep GitHub mini-project ready for APTS/APCFSS skill interviews.",
          ),
        freeLinks =
          listOf(
            GoalLearningLink("APPSC Official Portal", "APPSC", "https://psc.ap.gov.in/"),
            GoalLearningLink("SQL Practice Labs", "SQLBolt", "https://sqlbolt.com/"),
            GoalLearningLink("HTML & CSS Docs", "MDN", "https://developer.mozilla.org/en-US/docs/Learn"),
          ),
        sampleInterviewQuestions =
          listOf(
            "How would you design a simple database table for student/citizen records?",
            "What basic steps keep an office Wi-Fi and computer system secure?",
            "How do HTML forms send user data to a backend database?",
            "Basic Excel reporting: how do you filter district-wise counts quickly?",
          ),
        resumeTips =
          listOf(
            "For APTS/APCFSS technical drives, bring a clean 1-page resume with SQL + Web projects.",
            "Verify Telugu + English typing proficiency for Sachivalayam / Digital Assistant posts.",
            "Keep AP SBTET C-23 certificates & local study certificates organized.",
          ),
        requiredSkillIds = listOf(SKILL_HTML, SKILL_CSS, SKILL_JAVA, SKILL_PYTHON, SKILL_SQL, SKILL_GIT, SKILL_EXCEL, SKILL_NETWORKING, SKILL_APTITUDE),
      ),
    )

  val SKILLS: List<RequiredSkill> =
    listOf(
      RequiredSkill(
        id = SKILL_HTML,
        name = "HTML",
        category = "Web",
        timeline = "1–2 Weeks",
        whyTenglish = "Website skeleton idhi — idhi nerchukunte webpage structure instant ga ardham avuthundi!",
        topicMilestones =
          listOf(
            "Headings, paragraphs, links, images & lists",
            "Tables & semantic layout tags (header, nav, main, footer)",
            "Forms, inputs, labels & basic validation attributes",
          ),
        starterUrl = "https://developer.mozilla.org/en-US/docs/Learn/HTML",
        starterLabel = "MDN HTML Guide",
        linkedJobIds = listOf("job_jr_web_dev", "job_rrb", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_CSS,
        name = "CSS",
        category = "Web",
        timeline = "2–3 Weeks",
        whyTenglish = "Simple HTML ni modern mobile-friendly look ki change chese magic tool idhi.",
        topicMilestones =
          listOf(
            "Selectors, colors, fonts & Box Model (margin, border, padding)",
            "Flexbox & CSS Grid for neat card layouts",
            "Media queries for phone, tablet & desktop responsiveness",
          ),
        starterUrl = "https://www.freecodecamp.org/learn/2022/responsive-web-design/",
        starterLabel = "freeCodeCamp CSS",
        linkedJobIds = listOf("job_jr_web_dev", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_JAVA,
        name = "Java",
        category = "Programming",
        timeline = "4–6 Weeks",
        whyTenglish = "AP SBTET C-23 Sem 4 లో untundi + Android & backend jobs ki solid base istundi.",
        topicMilestones =
          listOf(
            "Variables, loops, arrays & functions",
            "OOP pillars: Class, Object, Inheritance, Polymorphism, Encapsulation",
            "Collections (ArrayList, HashMap) & Exception Handling",
          ),
        starterUrl = "https://www.geeksforgeeks.org/java/",
        starterLabel = "Java Tutorials",
        linkedJobIds = listOf("job_jr_web_dev", "job_rrb", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_PYTHON,
        name = "Python",
        category = "Programming",
        timeline = "3–4 Weeks",
        whyTenglish = "English la easy syntax — automation, data analytics & quick scripts ki best friend!",
        topicMilestones =
          listOf(
            "Syntax, variables, loops & conditionals",
            "Lists, dictionaries, tuples & reusable functions",
            "Reading CSV/text files & simple automation scripts",
          ),
        starterUrl = "https://www.freecodecamp.org/learn/scientific-computing-with-python/",
        starterLabel = "Python Course",
        linkedJobIds = listOf("job_jr_web_dev", "job_network_tech", "job_data_analytics", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_SQL,
        name = "SQL (Beginner → Advanced)",
        category = "Database",
        timeline = "3–5 Weeks",
        whyTenglish = "Data Entry nundi Software Dev daka prathi interview lo SQL pakka adugutharu — okkasari nerchukunte life set!",
        topicMilestones =
          listOf(
            "Beginner: SELECT, WHERE, ORDER BY, LIMIT, INSERT, UPDATE, DELETE",
            "Intermediate: Primary/Foreign Keys, GROUP BY, HAVING, INNER & LEFT JOIN",
            "Advanced: Subqueries, CASE WHEN, Views, Indexes & query optimization basics",
          ),
        starterUrl = "https://sqlbolt.com/",
        starterLabel = "SQLBolt Interactive",
        linkedJobIds =
          listOf(
            "job_jr_web_dev",
            "job_network_tech",
            "job_data_entry",
            "job_data_analytics",
            "job_ssc_je",
            "job_rrb",
            "job_state_it",
          ),
      ),
      RequiredSkill(
        id = SKILL_GIT,
        name = "Git & GitHub",
        category = "Tools",
        timeline = "1 Week",
        whyTenglish = "Nee code backup & portfolio proof — recruiters GitHub link chusthe confidence peruguthundi.",
        topicMilestones =
          listOf(
            "git init, status, add, commit basics",
            "Branching, merging & resolving simple conflicts",
            "Pushing projects & writing a clean README.md on GitHub",
          ),
        starterUrl = "https://skills.github.com/",
        starterLabel = "GitHub Skills",
        linkedJobIds = listOf("job_jr_web_dev", "job_data_analytics", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_EXCEL,
        name = "Excel",
        category = "Productivity",
        timeline = "2 Weeks",
        whyTenglish = "Data Entry, Data Analytics & State IT offices lo roju use chese evergreen skill.",
        topicMilestones =
          listOf(
            "Formatting, sorting, filtering & freeze panes",
            "Removing duplicates, data validation & conditional formatting",
            "Pivot Tables & clean summary charts for reports",
          ),
        starterUrl = "https://support.microsoft.com/excel",
        starterLabel = "Microsoft Excel Guide",
        linkedJobIds = listOf("job_network_tech", "job_data_entry", "job_data_analytics", "job_ssc_je", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_NETWORKING,
        name = "Networking Basics",
        category = "Supporting Skill",
        timeline = "2–3 Weeks",
        whyTenglish = "Network Technician, SSC JE & RRB CBT 2 lo direct scoring topic — C-23 lo kuda undi!",
        topicMilestones =
          listOf(
            "OSI & TCP/IP layers + common ports (80, 443, 22, 53)",
            "IPv4 addressing, subnetting basics, DNS & DHCP",
            "CLI troubleshooting: ping, ipconfig, tracert, nslookup",
          ),
        starterUrl = "https://www.geeksforgeeks.org/computer-network-tutorials/",
        starterLabel = "Networking Notes",
        linkedJobIds = listOf("job_network_tech", "job_ssc_je", "job_rrb", "job_state_it"),
      ),
      RequiredSkill(
        id = SKILL_EXCEL_TYPING,
        name = "Excel Formulas & Typing Speed",
        category = "Supporting Skill",
        timeline = "Daily 15 mins",
        whyTenglish = "30–40 WPM typing + VLOOKUP/IF formulas unte Data Entry & MIS rounds super fast clear avuthay!",
        topicMilestones =
          listOf(
            "Core formulas: SUM, AVERAGE, COUNTIF, SUMIF, IF",
            "Lookup & text cleanup: VLOOKUP/XLOOKUP, TRIM, CONCAT",
            "Touch typing drills: target 35+ WPM with 95% accuracy",
          ),
        starterUrl = "https://www.typingclub.com/",
        starterLabel = "TypingClub Practice",
        linkedJobIds = listOf("job_data_entry", "job_data_analytics", "job_rrb"),
      ),
      RequiredSkill(
        id = SKILL_APTITUDE,
        name = "Aptitude & Reasoning",
        category = "Supporting Skill",
        timeline = "Daily 30–45 mins",
        whyTenglish = "SSC JE, RRB & IT fresher screening rounds ki rank booster idhi — daily konchem practice chalu!",
        topicMilestones =
          listOf(
            "Maths: Percentages, Ratios, Time & Work, Profit & Loss, Speed-Distance",
            "Reasoning: Number series, Coding-Decoding, Blood Relations, Syllogisms",
            "Weekly timed mini-mock to master speed without negative marks",
          ),
        starterUrl = "https://www.indiabix.com/aptitude/questions-and-answers/",
        starterLabel = "IndiaBIX Practice",
        linkedJobIds = listOf("job_data_analytics", "job_ssc_je", "job_rrb", "job_state_it"),
      ),
    )

  fun findJob(jobId: String?): JobOpportunity? = JOBS.firstOrNull { it.id == jobId }
  fun findSkill(skillId: String?): RequiredSkill? = SKILLS.firstOrNull { it.id == skillId }
}
