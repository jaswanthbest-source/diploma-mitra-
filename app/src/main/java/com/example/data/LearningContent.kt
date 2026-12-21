package com.example.data

// ============================================================================
// EDITABLE CONTENT ARRAYS FOR DIPLOMAMITRA
// Update topics, career roadmaps, free resources, projects, English lessons,
// and doubt knowledge-base entries directly here!
// ============================================================================

data class SimpleTopic(
  val id: String,
  val title: String,
  val category: String,
  val simpleExplanation: String,
  val realLifeAnalogy: String,
  val simplerTenglish: String,
  val simplerTeluguUnicode: String = "",
)

data class CareerMilestone(
  val stepNumber: Int,
  val title: String,
  val timeframe: String,
  val details: String,
  val tenglishTip: String,
)

data class CareerPath(
  val id: String,
  val tabTitle: String,
  val subtitle: String,
  val milestones: List<CareerMilestone>,
)

data class FreeResource(
  val id: String,
  val title: String,
  val provider: String,
  val category: String, // Networking, Coding, DBMS, English, ECET
  val level: String, // Beginner, Intermediate
  val language: String, // Telugu / Tenglish, Simple English
  val description: String,
  val url: String,
  val offlineCheatSheet: String = "",
)

data class PracticalProject(
  val id: String,
  val title: String,
  val difficulty: String, // Beginner, Intermediate, Advanced
  val skillsLearned: List<String>,
  val summary: String,
  val tenglishTip: String,
  val steps: List<String>,
)

data class DailyEnglishLesson(
  val id: Int,
  val word: String,
  val pronunciationHint: String,
  val teluguMeaning: String,
  val teluguUnicodeMeaning: String,
  val simpleMeaning: String,
  val exampleSentence: String,
  val speakingTask: String,
  val quizQuestion: String,
  val quizOptions: List<String>,
  val correctOptionIndex: Int,
  val quizExplanation: String,
)

data class DoubtEntrySeed(
  val keywords: List<String>,
  val sampleQuestion: String,
  val answer: String,
)

// 1. SIMPLE EXPLANATIONS (Tough technical topics -> Easy English + Tenglish + తెలుగు)
val EDITABLE_TOPICS: List<SimpleTopic> =
  listOf(
    SimpleTopic(
      id = "networking_ip_tcp",
      title = "IP Address, TCP & HTTP",
      category = "Networking",
      simpleExplanation =
        "Every device on the internet gets a unique address called an IP Address so data knows where to go. TCP breaks a big message into small packets and makes sure none are lost. HTTP is the rulebook your browser uses to ask a server for a webpage.",
      realLifeAnalogy =
        "Think of sending a wedding invitation card by registered post: IP Address = house door number, TCP = tracking receipt that confirms every card arrived safely, HTTP = the polite letter format inside.",
      simplerTenglish =
        "Chala simple! Mee phone ki internet lo oka door number untadi — ade IP Address. Meeru WhatsApp lo pedda photo pampithe, TCP daani chinna pieces (packets) ga chesi pampistadi, anni sarigga cheraya leda check chestadi. Website open chesinappudu browser server ni 'ee page ivvu' ani adige basha ne HTTP!",
      simplerTeluguUnicode =
        "చాలా సింపుల్! మీ ఫోన్‌కి ఇంటర్నెట్‌లో ఒక ఇంటి నంబర్ ఉంటుంది — అదే IP Address. మీరు WhatsApp లో పెద్ద ఫోటో పంపితే, TCP దాన్ని చిన్న ప్యాకెట్లుగా విభజించి పంపి, అన్నీ సరిగ్గా చేరాయో లేదో చెక్ చేస్తుంది. వెబ్‌సైట్ ఓపెన్ చేసినప్పుడు బ్రౌజర్ సర్వర్‌ను 'ఈ పేజీ ఇవ్వు' అని అడిగే భాషే HTTP!",
    ),
    SimpleTopic(
      id = "oop_concepts",
      title = "OOP: Class, Object & Inheritance",
      category = "Programming",
      simpleExplanation =
        "Object-Oriented Programming organizes code like real things. A Class is a blueprint or design. An Object is the real item created from that blueprint. Inheritance lets a new class reuse features from an existing class so you do not rewrite code.",
      realLifeAnalogy =
        "A Class is the idli-maker mould. Each actual idli you make from it is an Object. Inheritance is like a basic bike design reused to build a sports bike with extra gears!",
      simplerTenglish =
        "Tension padakandi — Class ante oka blueprint (plan) matrame, daani valla real thing raadu. Aa plan use chesi chesina real item ne Object antaru. Example: 'Student' anedi Class ayithe, 'Ravi' and 'Sita' anedi Objects. Inheritance ante pedda class nundi features free ga teesukovadam.",
      simplerTeluguUnicode =
        "టెన్షన్ పడకండి — Class అంటే ఒక బ్లూప్రింట్ (డిజైన్) మాత్రమే. ఆ డిజైన్‌ను ఉపయోగించి తయారుచేసిన అసలు వస్తువునే Object అంటారు. ఉదాహరణకు 'Student' అనేది Class అయితే, 'Ravi' మరియు 'Sita' అనేవి Objects. Inheritance అంటే ఒక క్లాస్ ఫీచర్లను మరో క్లాస్ తిరిగి ఉపయోగించుకోవడం.",
    ),
    SimpleTopic(
      id = "dbms_sql_keys",
      title = "DBMS: Primary Key & Foreign Key",
      category = "Databases",
      simpleExplanation =
        "A database stores data in neat tables (rows and columns). A Primary Key uniquely identifies every single row in a table (no duplicates allowed). A Foreign Key links one table to another table using that unique ID.",
      realLifeAnalogy =
        "In college, your Roll Number is your Primary Key — no two students in a class share it. When the Library register writes your Roll Number next to a book you borrowed, that Roll Number acts as a Foreign Key!",
      simplerTenglish =
        "Okka line lo cheppalante: Table lo prathi student ki oka unique ID undali kada (like Roll Number or Aadhaar) — ade Primary Key (duplicate undakudadu, empty undakudadu). Aa Roll Number ni inkoka table (like Fee Table or Marks Table) lo link cheste, daani Foreign Key antaru!",
      simplerTeluguUnicode =
        "ఒక్క లైన్‌లో చెప్పాలంటే: టేబుల్‌లో ప్రతి విద్యార్థికి ఒక యూనిక్ ID ఉండాలి కదా (రోల్ నంబర్ లాగా) — అదే Primary Key (డూప్లికేట్ లేదా ఖాళీ ఉండకూడదు). ఆ రోల్ నంబర్‌ను మరో టేబుల్ (ఫీజు లేదా మార్కుల టేబుల్) లో లింక్ చేస్తే, దాన్ని Foreign Key అంటారు!",
    ),
    SimpleTopic(
      id = "api_rest",
      title = "What is an API?",
      category = "Web & Apps",
      simpleExplanation =
        "An API (Application Programming Interface) is a bridge that lets two different apps talk to each other safely. Your mobile app sends a request to the API, and the API brings back only the needed data from the server.",
      realLifeAnalogy =
        "You sit at a restaurant table (your app) and the kitchen has the food (server database). You do not walk into the kitchen yourself! The waiter (API) takes your order to the kitchen and brings back your dosa.",
      simplerTenglish =
        "Hotel waiter example gurthu pettukondi! Meeru direct ga kitchen loki velli cook chesukoru kada. Waiter mee order teesukoni kitchen ki cheptadu, malli food techi istadu. Phone app ki server ki madhya ilane pani chese waiter ne API antaru!",
      simplerTeluguUnicode =
        "హోటల్ వెయిటర్ ఉదాహరణ గుర్తుపెట్టుకోండి! మీరు నేరుగా కిచెన్‌లోకి వెళ్లి వండుకోరు కదా. వెయిటర్ మీ ఆర్డర్ తీసుకొని కిచెన్‌కు చెప్పి, తిరిగి భోజనం తెచ్చి ఇస్తాడు. మొబైల్ యాప్‌కు, సర్వర్‌కు మధ్య ఇలా పని చేసే మధ్యవర్తినే API అంటారు!",
    ),
    SimpleTopic(
      id = "os_process_thread",
      title = "OS: Process vs Thread",
      category = "Operating Systems",
      simpleExplanation =
        "A Process is a full program running in memory with its own separate space (like Chrome or Music Player). A Thread is a tiny worker inside a process. One process can have multiple threads sharing memory to do tasks together.",
      realLifeAnalogy =
        "A Process is an entire kitchen in a restaurant. Threads are the multiple chefs working inside that same kitchen — one chops onions while another boils water, sharing the same stove and fridge.",
      simplerTenglish =
        "Meeru phone lo Spotify open cheste adi oka Process. Aa app lopala okate time lo song play avuthundi, lyrics load avuthunnayi, download kuda jarugutundi — ee chinna chinna workers ne Threads antaru. Oka Process lo chala Threads kalisi pani chestayi!",
      simplerTeluguUnicode =
        "మీరు ఫోన్‌లో ఒక యాప్ ఓపెన్ చేస్తే అది ఒక Process. ఆ యాప్ లోపల ఒకే సమయంలో పాట ప్లే అవడం, లిరిక్స్ రావడం, డౌన్‌లోడ్ అవడం జరుగుతాయి — ఈ చిన్న వర్కర్లనే Threads అంటారు. ఒక Process లో చాలా Threads కలిసి పని చేస్తాయి!",
    ),
    SimpleTopic(
      id = "dsa_stack_queue",
      title = "Data Structures: Stack & Queue",
      category = "Data Structures",
      simpleExplanation =
        "A Stack follows LIFO (Last In, First Out) — the last item you put on top is the first one you take out. A Queue follows FIFO (First In, First Out) — the first one in line gets served first.",
      realLifeAnalogy =
        "Stack = pile of plates at a marriage buffet (you pick the top plate first). Queue = bus ticket counter line (whoever came first gets the ticket first).",
      simplerTenglish =
        "Chala easy! Stack ante steel plates okadaanipaina okati pettinattu — paina unna plate ne first teestam (LIFO). Queue ante cinema theatre ticket line — mundu vachina vaallaki mundu ticket (FIFO). Undo button Stack use chestadi, Printer Queue use chestadi!",
      simplerTeluguUnicode =
        "చాలా సులభం! Stack అంటే ఒకదానిపై ఒకటి పెట్టిన ప్లేట్లు — పైన ఉన్న ప్లేట్‌నే మొదట తీసుకుంటాం (LIFO). Queue అంటే టికెట్ క్యూ లైన్ — ముందు వచ్చిన వారికి ముందు టికెట్ వస్తుంది (FIFO). Undo బటన్ Stack వాడుతుంది, ప్రింటర్ Queue వాడుతుంది!",
    ),
  )

// 2. CAREER ROADMAP ("After Diploma" Tab Switcher)
val EDITABLE_CAREER_PATHS: List<CareerPath> =
  listOf(
    CareerPath(
      id = "ecet",
      tabTitle = "ECET & B.Tech",
      subtitle = "Lateral entry directly into 2nd year B.Tech — best if you want a degree & campus placements.",
      milestones =
        listOf(
          CareerMilestone(
            stepNumber = 1,
            title = "Clear all Diploma Backlogs Early",
            timeframe = "Semesters 4 - 5",
            details = "Focus on passing every subject cleanly. Zero backlogs keep your ECET counselling stress-free.",
            tenglishTip = "Backlogs unte tension avuthundi — daily 1 hour previous papers solve cheyandi, easy ga pass avutaru.",
          ),
          CareerMilestone(
            stepNumber = 2,
            title = "Master ECET Core Basics (MPC + Branch)",
            timeframe = "3 - 4 Months before ECET",
            details = "Maths (50 marks), Physics (25), Chemistry (25), and your Engineering Branch (100 marks). Focus on formulas & MCQs.",
            tenglishTip = "Branch paper lo 100 marks untayi! Textbook definitions and small formulas notebook lo rasukondi.",
          ),
          CareerMilestone(
            stepNumber = 3,
            title = "Write AP/TS ECET & Rank Counselling",
            timeframe = "May - July",
            details = "Check fee reimbursement eligibility, list top govt & autonomous colleges first during web options.",
            tenglishTip = "Web options pettetappudu seniors or teachers guidance teesukondi — college fees check cheyandi.",
          ),
          CareerMilestone(
            stepNumber = 4,
            title = "Join 2nd Year B.Tech & Build Projects",
            timeframe = "B.Tech 2nd - 4th Year",
            details = "Start coding/core skills from Day 1 of 2nd year so you are ahead for campus placements.",
            tenglishTip = "B.Tech lo English fluency kosam daily 5 mins practice continue cheyandi!",
          ),
        ),
    ),
    CareerPath(
      id = "jobs",
      tabTitle = "Direct Jobs",
      subtitle = "Start earning right after diploma via Govt exams, NATS Apprenticeships, or Junior Technician roles.",
      milestones =
        listOf(
          CareerMilestone(
            stepNumber = 1,
            title = "Register on NATS Apprenticeship Portal",
            timeframe = "Final Semester",
            details = "National Apprenticeship Training Scheme (NATS) gives 1-year paid industrial training (Rs. 8,000+ stipend) in top PSUs & companies.",
            tenglishTip = "Idi 100% free govt portal! Diploma tarvata first job experience kosam best step.",
          ),
          CareerMilestone(
            stepNumber = 2,
            title = "Target Junior Engineer (JE) Exams",
            timeframe = "3 - 6 Months Prep",
            details = "Prepare for SSC JE, RRB JE, State Electricity Boards (TRANSCO/GENCO), and ISRO/DRDO Technical Assistant posts.",
            tenglishTip = "Govt jobs ki core subjects + basic aptitude chalu. Rozu oka mock test rayandi.",
          ),
          CareerMilestone(
            stepNumber = 3,
            title = "Build a 1-Page Clean Resume + GitHub",
            timeframe = "2 Weeks",
            details = "Highlight your diploma mini-project, lab skills, and 2 practical projects with simple, clear bullet points.",
            tenglishTip = "Pedda pedda English words avasaram ledu — mee project em chestundo simple ga rayandi.",
          ),
          CareerMilestone(
            stepNumber = 4,
            title = "Apply for Junior Support / Dev / Testing Roles",
            timeframe = "Ongoing",
            details = "Look for IT Support, QA Testing, Junior Web Developer, or Network Technician openings in Hyderabad, Vizag, & Vijayawada.",
            tenglishTip = "Small company lo join ayina parvaledu — first experience chala value istadi!",
          ),
        ),
    ),
    CareerPath(
      id = "certs",
      tabTitle = "Free Certs",
      subtitle = "Zero-cost verified certificates that add real weight to your resume without spending money.",
      milestones =
        listOf(
          CareerMilestone(
            stepNumber = 1,
            title = "NPTEL / SWAYAM (Free to Learn)",
            timeframe = "4 - 8 Weeks",
            details = "IIT professors teach C, Python, DBMS, and Networking for free. Watch lectures & solve assignments.",
            tenglishTip = "Videos completely free! Exam fee optional, scholarship kuda untadi SC/ST/EWS students ki.",
          ),
          CareerMilestone(
            stepNumber = 2,
            title = "Cisco Networking Academy (Skills for All)",
            timeframe = "3 - 4 Weeks",
            details = "Free beginner badges in Networking Basics, Cybersecurity, and Python with interactive Packet Tracer labs.",
            tenglishTip = "Cisco badge resume lo unte IT Support & Networking jobs lo chala plus avuthundi.",
          ),
          CareerMilestone(
            stepNumber = 3,
            title = "freeCodeCamp Responsive Web & JS",
            timeframe = "4 - 6 Weeks",
            details = "Learn HTML, CSS, and JavaScript by building 5 real projects and earn a free verified certificate.",
            tenglishTip = "Mobile browser lo kuda practice cheyachu — laptop lekapoyina start cheyandi!",
          ),
          CareerMilestone(
            stepNumber = 4,
            title = "Google Career Essentials / Microsoft Learn",
            timeframe = "2 - 4 Weeks",
            details = "Free learning paths for Cloud Basics, Git & GitHub, and Workplace English communication.",
            tenglishTip = "LinkedIn profile create chesi mee certificates akkada add cheyandi.",
          ),
        ),
    ),
    CareerPath(
      id = "skills",
      tabTitle = "Core Skills",
      subtitle = "Focus on 4 practical skills that employers check in interviews, even if your English is still growing.",
      milestones =
        listOf(
          CareerMilestone(
            stepNumber = 1,
            title = "One Strong Programming Language",
            timeframe = "Month 1",
            details = "Pick Python, Java, or C. Understand loops, arrays, functions, and basic OOP instead of learning 5 languages poorly.",
            tenglishTip = "Oka language ni baaga nerchukondi chalu — logic okkate anni languages lo!",
          ),
          CareerMilestone(
            stepNumber = 2,
            title = "SQL & Database Fundamentals",
            timeframe = "Month 2",
            details = "Practice SELECT, INSERT, UPDATE, JOIN, and table relationships on free online SQL sandboxes.",
            tenglishTip = "Prathi software job interview lo 2-3 SQL queries adugutaru — idi miss avvakandi.",
          ),
          CareerMilestone(
            stepNumber = 3,
            title = "Git, GitHub & Linux Basics",
            timeframe = "Month 3",
            details = "Learn how to save code on GitHub and use 15 basic Linux terminal commands.",
            tenglishTip = "Mee code GitHub lo unte interviewers ki mee work direct ga kanipistadi.",
          ),
          CareerMilestone(
            stepNumber = 4,
            title = "Clear Communication (Simple English)",
            timeframe = "Daily 5 Mins",
            details = "You do not need fancy accent or big words. Practice explaining your project in 5 clear, slow sentences.",
            tenglishTip = "Simple English lo clear ga cheppagaligithe chalu — perfection avasaram ledu!",
          ),
        ),
    ),
  )

// 3. FREE RESOURCES (Filterable by Category, Level, Language + Offline Quick Notes!)
val EDITABLE_RESOURCES: List<FreeResource> =
  listOf(
    FreeResource(
      id = "res_telugu_web_guru",
      title = "Telugu Web Guru — Java, Python & Web",
      provider = "YouTube (Telugu)",
      category = "Coding",
      level = "Beginner",
      language = "Telugu / Tenglish",
      description = "Step-by-step coding tutorials explained warmly in pure Telugu for beginners.",
      url = "https://www.youtube.com/@teluguwebguru",
      offlineCheatSheet =
        """
        Java & Python Starter Notes (Offline)
        - Java Class:
          class Student {
            String name;
            void greet() { System.out.println("Hi " + name); }
          }
        - Python Loop:
          for i in range(1, 6):
              print("Day", i)
        - Tip: Start with variables -> if/else -> for/while loops -> functions -> OOP.
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_vamsi_bhavani",
      title = "Vamsi Bhavani — C, DSA & Career Guidance",
      provider = "YouTube (Telugu)",
      category = "Coding",
      level = "Beginner",
      language = "Telugu / Tenglish",
      description = "Clear C programming, Data Structures, and honest engineering career advice in Telugu.",
      url = "https://www.youtube.com/@VamsiBhavani",
      offlineCheatSheet =
        """
        C & DSA Quick Notes (Offline)
        - Array Indexing starts at 0: int a[5] = {10, 20, 30, 40, 50};
        - Pointer stores address: int x = 5; int *p = &x;
        - Time Complexity Order (Fastest -> Slowest):
          O(1) < O(log n) < O(n) < O(n log n) < O(n^2)
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_jennys_lectures",
      title = "Jenny's Lectures — DBMS, OS & DSA",
      provider = "YouTube",
      category = "DBMS",
      level = "Beginner",
      language = "Simple English",
      description = "Slow-paced, crystal clear board explanations ideal for diploma semester exams & ECET.",
      url = "https://www.youtube.com/@JennyslecturesCSIT",
      offlineCheatSheet =
        """
        DBMS & OS Exam Revision (Offline)
        - Normalization Goal: Remove Update, Insert, Delete anomalies.
        - 1NF -> Atomic cell values | 2NF -> Full functional dependency | 3NF -> No transitive dependency.
        - OS CPU Scheduling:
          * FCFS (Simple, convoy effect)
          * SJF (Minimum average waiting time)
          * Round Robin (Fair time quantum, best for time-sharing)
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_cisco_net",
      title = "Cisco Skills for All — Networking Basics",
      provider = "Cisco Networking Academy",
      category = "Networking",
      level = "Beginner",
      language = "Simple English",
      description = "Free interactive networking course with a shareable digital badge.",
      url = "https://skillsforall.com/",
      offlineCheatSheet =
        """
        Networking Fundamentals (Offline)
        - Router operates at Layer 3 (Network, IP addresses).
        - Switch operates at Layer 2 (Data Link, MAC addresses).
        - Hub operates at Layer 1 (Physical, broadcasts to all ports).
        - Private IPv4 Ranges: 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16.
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_neso_academy",
      title = "Neso Academy — Computer Networks & Digital Logic",
      provider = "YouTube",
      category = "Networking",
      level = "Intermediate",
      language = "Simple English",
      description = "Top-rated structured playlists covering OSI model, TCP/IP, subnetting, and ECET basics.",
      url = "https://www.youtube.com/@nesoacademy",
      offlineCheatSheet =
        """
        Subnetting & TCP/IP Quick Sheet (Offline)
        - /24 Subnet Mask = 255.255.255.0 -> 2^8 - 2 = 254 usable hosts.
        - /25 Subnet Mask = 255.255.255.128 -> 126 usable hosts per subnet.
        - TCP 3-Way Handshake: SYN -> SYN-ACK -> ACK.
        - UDP is connectionless & faster (used for live video/DNS).
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_sqlbolt",
      title = "SQLBolt — Interactive SQL Practice",
      provider = "SQLBolt.com",
      category = "DBMS",
      level = "Beginner",
      language = "Simple English",
      description = "Learn SQL queries directly in your browser with small interactive exercises.",
      url = "https://sqlbolt.com/",
      offlineCheatSheet =
        """
        Essential SQL Queries (Offline)
        1. SELECT name, marks FROM students WHERE marks >= 75 ORDER BY marks DESC;
        2. SELECT branch, COUNT(*) FROM students GROUP BY branch;
        3. INNER JOIN:
           SELECT s.name, b.title FROM students s
           INNER JOIN books b ON s.roll = b.issued_to;
        4. UPDATE students SET marks = 85 WHERE roll = 101;
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_freecodecamp",
      title = "freeCodeCamp — Web Design & JS",
      provider = "freeCodeCamp.org",
      category = "Coding",
      level = "Intermediate",
      language = "Simple English",
      description = "Hands-on coding lessons and free certificates with zero ads or fees.",
      url = "https://www.freecodecamp.org/",
      offlineCheatSheet =
        """
        HTML + CSS + JS Mini Reference (Offline)
        - Semantic Tags: <header>, <nav>, <main>, <article>, <footer>.
        - Responsive CSS:
          .grid { display: flex; flex-wrap: wrap; gap: 12px; }
        - JS Fetch Pattern:
          const res = await fetch(url);
          const data = await res.json();
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_nptel",
      title = "SWAYAM / NPTEL — Free IIT Lectures",
      provider = "Govt. of India",
      category = "ECET",
      level = "Intermediate",
      language = "Simple English",
      description = "Strong conceptual video lectures for core engineering subjects and competitive prep.",
      url = "https://swayam.gov.in/",
      offlineCheatSheet =
        """
        NPTEL + ECET Exam Strategy (Offline)
        - Watch 1.25x speed and pause to write key definitions in a small notebook.
        - Solve weekly assignment MCQs yourself before checking solutions.
        - Scholarship Info: SC/ST/OBC-NCL/PwD/EWS candidates often get 50% exam fee waiver.
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_ecet_prep_telugu",
      title = "AP/TS ECET Maths & Physics Playlists",
      provider = "YouTube (Telugu)",
      category = "ECET",
      level = "Beginner",
      language = "Telugu / Tenglish",
      description = "Shortcut tricks and previous ECET paper solutions explained in Tenglish.",
      url = "https://www.youtube.com/results?search_query=ap+ts+ecet+preparation+telugu",
      offlineCheatSheet =
        """
        ECET 200-Mark Blueprint (Offline)
        - Engineering Mathematics: 50 Marks (Matrices, Calculus, DE, Laplace)
        - Physics: 25 Marks (Units, Optics, Semiconductors, Thermodynamics)
        - Chemistry: 25 Marks (Atomic Structure, Electrochemistry, Polymers, Water)
        - CME Branch Paper: 100 Marks (DE, OS, C/DSA, DBMS, Java, CN, Web, SE)
        - Total = 200 Marks (No Negative Marking in AP ECET!).
        """.trimIndent(),
    ),
    FreeResource(
      id = "res_bbc_english",
      title = "BBC Learning English — 6 Minute English",
      provider = "BBC Learning",
      category = "English",
      level = "Beginner",
      language = "Simple English",
      description = "Short, slow, everyday spoken English episodes with full readable scripts.",
      url = "https://www.bbc.co.uk/learningenglish/",
      offlineCheatSheet =
        """
        Daily Spoken English Starters (Offline)
        - Asking politely: "Could you please explain that again?"
        - In Viva: "My project solves [problem] using [technology]."
        - In Interview: "I am eager to learn and improve every day."
        - Practice Rule: Read 5 sentences aloud slowly every morning!
        """.trimIndent(),
    ),
  )

// 4. PRACTICAL PROJECTS (Beginner -> Advanced with interactive step checklists)
val EDITABLE_PROJECTS: List<PracticalProject> =
  listOf(
    PracticalProject(
      id = "proj_student_card",
      title = "Digital Student ID & Portfolio Card",
      difficulty = "Beginner",
      skillsLearned = listOf("HTML5", "CSS Flexbox", "Responsive Layout"),
      summary = "Build a clean one-page bio card showing your photo placeholder, diploma branch, skills, and contact links.",
      tenglishTip = "First project idi! Chala simple, kani mee resume link ga share cheyachu.",
      steps =
        listOf(
          "Create an index.html file with your name, branch, and college",
          "Add 3 skill badges (e.g., C, SQL, HTML)",
          "Style with soft rounded corners and centered layout using CSS",
          "Test how it looks on a small phone screen",
          "Upload the folder to GitHub Pages for a free live link",
        ),
    ),
    PracticalProject(
      id = "proj_attendance_calc",
      title = "75% Attendance & Internal Marks Calculator",
      difficulty = "Beginner",
      skillsLearned = listOf("JavaScript / Kotlin", "Conditionals", "Form Validation"),
      summary = "A super useful tool for diploma students to calculate how many classes they must attend to stay safely above 75%.",
      tenglishTip = "Prathi friend ki ee app use avuthundi! Logic clear ga untadi.",
      steps =
        listOf(
          "Create inputs for 'Total Classes Held' and 'Classes Attended'",
          "Calculate current percentage with 2 decimal places",
          "Show green message if >= 75%, or calculate classes needed to reach 75%",
          "Handle zero or negative input errors safely",
        ),
    ),
    PracticalProject(
      id = "proj_hostel_expense",
      title = "Hostel & Mess Monthly Expense Splitter",
      difficulty = "Intermediate",
      skillsLearned = listOf("Arrays & Objects", "Local Storage", "DOM / UI State"),
      summary = "Track shared room expenses (milk, Wi-Fi, tiffin, bus pass) and calculate per-roommate share automatically.",
      tenglishTip = "Interviewers real-life problem solving chustaru — idi manchi talking point!",
      steps =
        listOf(
          "Design an 'Add Expense' form (Item, Amount, Paid By)",
          "Save all entries in local storage so refresh doesn't erase them",
          "Display category totals and per-person split calculation",
          "Add a 'Delete' or 'Clear Month' button with confirmation",
        ),
    ),
    PracticalProject(
      id = "proj_library_db",
      title = "College Library Book Tracker (SQL + App)",
      difficulty = "Intermediate",
      skillsLearned = listOf("DBMS Schema", "Primary/Foreign Keys", "CRUD Queries"),
      summary = "Manage books, student roll numbers, issue dates, and late-return reminders using normalized database tables.",
      tenglishTip = "DBMS subject concepts (PK, FK, Joins) ikkada practical ga artham avuthayi.",
      steps =
        listOf(
          "Design 2 tables: Books (book_id, title, qty) and Borrowed (id, roll_no, book_id, due_date)",
          "Write SQL queries to issue a book and reduce available quantity",
          "Write a JOIN query to list overdue books with student roll numbers",
          "Add search by book title or author name",
        ),
    ),
    PracticalProject(
      id = "proj_lan_monitor",
      title = "Mini Network Ping & Port Checker",
      difficulty = "Advanced",
      skillsLearned = listOf("TCP/IP Basics", "Socket Programming", "Error Handling"),
      summary = "A Python/Java CLI or desktop utility that checks if college servers or websites are reachable and measures response time.",
      tenglishTip = "Networking branch & IT support roles ki ee project chala impressive ga untadi!",
      steps =
        listOf(
          "Read a list of hostnames/IPs from a text file",
          "Attempt TCP socket connection on ports 80 and 443 with timeout",
          "Measure and print response latency in milliseconds",
          "Save status report (UP/DOWN) with timestamp to a log file",
        ),
    ),
  )

// 5. DAILY 5-MINUTE ENGLISH PRACTICE
val EDITABLE_ENGLISH_LESSONS: List<DailyEnglishLesson> =
  listOf(
    DailyEnglishLesson(
      id = 0,
      word = "Consistent",
      pronunciationHint = "kuhn-SIS-tuhnt",
      teluguMeaning = "Nirantharamga / Daily oka chinna step veyadam",
      teluguUnicodeMeaning = "నిరంతరంగా / ప్రతిరోజూ క్రమం తప్పకుండా చేయడం",
      simpleMeaning = "Doing something regularly without giving up, even if it is just 15 minutes a day.",
      exampleSentence = "I am trying to be consistent with my coding practice every evening.",
      speakingTask = "Say aloud 3 times slowly: 'I study consistently for 20 minutes every day.'",
      quizQuestion = "Which sentence uses 'consistent' correctly?",
      quizOptions =
        listOf(
          "She is consistent — she practices English every morning.",
          "The bus was consistent heavy today.",
          "I want to consistent my exam tomorrow.",
        ),
      correctOptionIndex = 0,
      quizExplanation = "Correct! 'Consistent' describes steady, regular effort.",
    ),
    DailyEnglishLesson(
      id = 1,
      word = "Clarify",
      pronunciationHint = "KLAR-uh-fai",
      teluguMeaning = "Doubt clear chesukovadam / Spashtam cheyadam",
      teluguUnicodeMeaning = "సందేహం నివృత్తి చేసుకోవడం / స్పష్టం చేయడం",
      simpleMeaning = "To make a confusing point clear or ask someone to explain it more simply.",
      exampleSentence = "Sir, could you please clarify this SQL join example once more?",
      speakingTask = "Say aloud in front of a mirror: 'Could you please clarify this point?'",
      quizQuestion = "When you don't understand a topic in class, what can you politely say?",
      quizOptions =
        listOf(
          "Could you clarify this concept, please?",
          "You clarify me right now.",
          "I am clarify about networking.",
        ),
      correctOptionIndex = 0,
      quizExplanation = "Great job! 'Could you clarify...' is polite and very professional in college or interviews.",
    ),
    DailyEnglishLesson(
      id = 2,
      word = "Collaborate",
      pronunciationHint = "kuh-LAB-uh-rayt",
      teluguMeaning = "Kalisi pani cheyadam (Team work)",
      teluguUnicodeMeaning = "ఇతరులతో కలిసి పనిచేయడం (టీమ్ వర్క్)",
      simpleMeaning = "To work together with classmates or teammates to finish a project.",
      exampleSentence = "Three of us collaborated to build our final-year diploma mini project.",
      speakingTask = "Say aloud: 'I enjoy collaborating with my teammates on lab projects.'",
      quizQuestion = "What does 'collaborate' mean?",
      quizOptions =
        listOf(
          "Work together as a team",
          "Cancel a meeting",
          "Copy someone else's code",
        ),
      correctOptionIndex = 0,
      quizExplanation = "Spot on! Interviewers love hearing how you collaborated on projects.",
    ),
    DailyEnglishLesson(
      id = 3,
      word = "Debugging",
      pronunciationHint = "dee-BUG-ing",
      teluguMeaning = "Code lo unna tappulu (errors) vethiki saricheyadam",
      teluguUnicodeMeaning = "కోడ్‌లోని తప్పులను (లోపాలను) వెతికి సరిచేయడం",
      simpleMeaning = "Finding and fixing mistakes in your program or circuit step by step.",
      exampleSentence = "I spent 20 minutes debugging my C program and finally fixed the loop.",
      speakingTask = "Say aloud: 'Debugging taught me how to stay patient and think clearly.'",
      quizQuestion = "If your code has an error and you are fixing it, you are:",
      quizOptions = listOf("Debugging", "Deleting", "Formatting"),
      correctOptionIndex = 0,
      quizExplanation = "Yes! Every senior developer spends half their time debugging — it's totally normal!",
    ),
    DailyEnglishLesson(
      id = 4,
      word = "Demonstrate",
      pronunciationHint = "DEM-uhn-strayt",
      teluguMeaning = "Cheyadam dwara chupinchadam (Demo ivvadam)",
      teluguUnicodeMeaning = "చేసి చూపించడం (ప్రాక్టికల్ డెమో ఇవ్వడం)",
      simpleMeaning = "To clearly show how something works using an example or live demo.",
      exampleSentence = "Let me demonstrate how our attendance calculator works on a phone.",
      speakingTask = "Say aloud: 'Today I will demonstrate my mini project in two minutes.'",
      quizQuestion = "Choose the best match for 'demonstrate':",
      quizOptions =
        listOf(
          "Show clearly how something works",
          "Hide a mistake",
          "Forget an answer",
        ),
      correctOptionIndex = 0,
      quizExplanation = "Awesome! Use 'Let me demonstrate...' during your diploma viva!",
    ),
  )

// 6. DOUBT CORNER STARTER KNOWLEDGE BASE (Instant offline lookup + starter chips)
val EDITABLE_DOUBTS_KB: List<DoubtEntrySeed> =
  listOf(
    DoubtEntrySeed(
      keywords = listOf("english", "speak", "bhayam", "fear", "interview", "viva", "communication"),
      sampleQuestion = "English lo matladataniki bhayam ga undi. Interview lo em cheyali?",
      answer =
        "Chala normal idi — chala mandi Telugu medium & diploma students ki same feeling untadi! Interviewers mee accent or big English words chudaru; mee subject clarity matrame chustaru. Trick: Chinnaga, slow ga, simple words lo cheppandi (e.g., 'Sir, my project helps students track attendance'). Daily ikkada '5-Minute English' practice cheyandi — 3 weeks lo confidence automatic ga ostundi!",
    ),
    DoubtEntrySeed(
      keywords = listOf("ecet", "btech", "job", "after diploma", "degree", "salary"),
      sampleQuestion = "Diploma tarvata ECET rasi B.Tech cheyala leda direct job ki vellala?",
      answer =
        "Mee family situation batti decide cheyandi — rendu manchi options e! (1) Financial ga parvaledu & fee reimbursement unte, ECET rasi 2nd year B.Tech join avvandi; pedda software/core companies B.Tech adugutayi. (2) Immediate ga family ki support cheyalante, NATS Apprenticeship or JE exams/Junior Dev roles tho start cheyandi, tarvata distance/part-time options or experience tho grow avvochu.",
    ),
    DoubtEntrySeed(
      keywords = listOf("backlog", "fail", "supply", "arrear"),
      sampleQuestion = "Naaku 1-2 backlogs unnayi. Naaku job or ECET chance untada?",
      answer =
        "100% chance untadi! Backlogs unna chala mandi students ipdu manchi companies lo work chestunnaru. Tension padakandi — just mee current semester tho paatu backlogs ni first clear cheyataniki daily 45 minutes allocate cheyandi. Study Planner lo daani pettukondi. Once clear ayyaka, evaru backlogs gurinchi adugaru!",
    ),
    DoubtEntrySeed(
      keywords = listOf("pointer", "c language", "memory", "address"),
      sampleQuestion = "C language lo Pointer ante enti? Chala confusing ga undi.",
      answer =
        "Simple analogy: Mee friend intlo unna TV ni direct ga teesukurakunda, mee friend intiki velle 'Address' ni oka paper lo rasukunte — aa paper ne Pointer antaru! Normal variable value (like 10) store chestadi. Pointer variable aa 10 ekkada undo aa memory address ni store chestadi.",
    ),
    DoubtEntrySeed(
      keywords = listOf("laptop", "computer", "phone", "mobile", "coding"),
      sampleQuestion = "Naa daggara laptop ledu. Mobile phone tho coding nerchukovacha?",
      answer =
        "Avunu, start cheyachu! Free apps & browser websites (like Replit, Programiz Online Compiler, SQLBolt, freeCodeCamp) mobile lo baaga work avuthayi. College lab hours ni kuda full ga use chesukondi. Mundu logic & basics strong chesukunte, tarvata laptop vachinappudu fast ga speed pickup avutaru!",
    ),
    DoubtEntrySeed(
      keywords = listOf("join", "sql", "dbms", "table"),
      sampleQuestion = "SQL lo JOIN ante enti? Enduku use chestam?",
      answer =
        "Suppose 'Students' table lo Roll No & Name unnayi. 'Marks' table lo Roll No & Marks unnayi. Rendu tables nundi oke sari Student Name + Marks chudali ante, Roll No base chesukoni rendu tables ni kalipe command ne JOIN antaru!",
    ),
  )

fun generateOfflineDoubtLookup(question: String): String {
  val lower = question.lowercase()
  val matched =
    EDITABLE_DOUBTS_KB.firstOrNull { seed ->
      seed.keywords.any { kw -> lower.contains(kw) }
    }
  if (matched != null) {
    return matched.answer
  }
  return "Offline Guide: Ee question ki live AI answer kosam Google Sign-In + internet connect chesi 'Ask AI Mentor' try cheyandi. Mundu offline lo:\n" +
    "1) Learn tab lo C-23 CME subjects & Simple Explanations check cheyandi.\n" +
    "2) Free Resources card lo 'Read Offline Notes' open cheyandi.\n" +
    "3) Question ni 1-line lo break chesi chinnaga practice cheyandi!"
}
