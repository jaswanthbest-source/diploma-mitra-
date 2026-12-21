package com.example.data

// Verified AP SBTET C-23 Diploma in Computer Engineering (CME) Curriculum (Semesters 3 to 6)

data class C23Subject(
  val code: String,
  val title: String,
  val semester: String, // "Sem 3", "Sem 4", "Sem 5", "Sem 6"
  val category: String, // "Theory", "Practical Lab", "Industrial Training"
  val keyUnits: String,
  val tenglishTip: String,
  val teluguUnicodeTip: String,
  val offlineCheatSheet: String,
)

val AP_SBTET_C23_CME_SUBJECTS: List<C23Subject> =
  listOf(
    // ==================== 2nd Year - 3rd Semester ====================
    C23Subject(
      code = "CM-301",
      title = "Engineering Mathematics – II",
      semester = "Sem 3",
      category = "Theory",
      keyUnits = "Indefinite & Definite Integrals, Differential Equations, Laplace Transforms.",
      tenglishTip = "Standard integration & derivative formulas daily 10 mins practice cheyandi — ECET lo 50 marks base idi!",
      teluguUnicodeTip = "ఇంటిగ్రేషన్ & డిఫరెన్షియేషన్ ఫార్ములాలు రోజూ 10 నిమిషాలు ప్రాక్టీస్ చేయండి — ECET లో 50 మార్కుల బేస్ ఇదే!",
      offlineCheatSheet =
        """
        CM-301 Quick Formulas (Offline Sheet)
        1. ∫ x^n dx = x^(n+1)/(n+1) + C  (n != -1)
        2. ∫ (1/x) dx = log|x| + C   |   ∫ e^x dx = e^x + C
        3. ∫ sin(x) dx = -cos(x) + C |   ∫ cos(x) dx = sin(x) + C
        4. Integration by Parts: ∫ u dv = u*v - ∫ v du (Follow ILATE rule)
        5. First-Order Linear DE: dy/dx + Py = Q -> I.F. = e^(∫P dx), Sol: y*(I.F.) = ∫ Q*(I.F.) dx + C
        6. Laplace: L{1} = 1/s, L{t^n} = n!/s^(n+1), L{e^(at)} = 1/(s-a)
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-302",
      title = "Digital Electronics",
      semester = "Sem 3",
      category = "Theory",
      keyUnits = "Number Systems, Boolean Algebra, K-Maps, Adders/MUX, Flip-Flops, Counters & Registers.",
      tenglishTip = "K-Map grouping (2, 4, 8 cells) & Flip-Flop truth tables neat ga draw cheste full marks!",
      teluguUnicodeTip = "K-Map గ్రూపింగ్ (2, 4, 8 సెల్స్) మరియు ఫ్లిప్-ఫ్లాప్ ట్రూత్ టేబుల్స్ నీట్‌గా గీస్తే పూర్తి మార్కులు వస్తాయి!",
      offlineCheatSheet =
        """
        CM-302 Digital Electronics Cheat Sheet
        - De Morgan's Laws: (A+B)' = A'.B'   |   (A.B)' = A' + B'
        - Universal Gates: NAND and NOR can build any gate (NOT, AND, OR).
        - Half Adder: Sum = A XOR B, Carry = A.B
        - Full Adder: Sum = A XOR B XOR Cin, Cout = AB + Cin(A XOR B)
        - Flip-Flops: SR (S=1,R=1 invalid), JK (J=1,K=1 toggles), D (Delay: Qnext=D), T (Toggle).
        - 4-bit Ripple Counter needs 4 Flip-Flops (MOD-16).
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-303",
      title = "Operating Systems",
      semester = "Sem 3",
      category = "Theory",
      keyUnits = "OS Services, Process States, CPU Scheduling (FCFS, SJF, RR), Deadlocks, Paging & Virtual Memory.",
      tenglishTip = "Gantt chart draw chesi Turnaround Time & Waiting Time calculate cheyadam compulsory nerchukondi.",
      teluguUnicodeTip = "Gantt చార్ట్ గీసి Turnaround Time మరియు Waiting Time లెక్కించడం తప్పకుండా నేర్చుకోండి.",
      offlineCheatSheet =
        """
        CM-303 Operating Systems Cheat Sheet
        - Process States: New -> Ready -> Running -> Waiting -> Terminated.
        - Turnaround Time (TAT) = Completion Time - Arrival Time.
        - Waiting Time (WT) = TAT - Burst Time.
        - Deadlock 4 Coffman Conditions: Mutual Exclusion, Hold & Wait, No Preemption, Circular Wait.
        - Paging eliminates External Fragmentation; Segmentation supports logical user view.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-304",
      title = "Data Structures Through C",
      semester = "Sem 3",
      category = "Theory",
      keyUnits = "Pointers, Linked Lists (Single/Double), Stacks, Queues, Trees (BST), Sorting & Searching.",
      tenglishTip = "Stack push/pop, Binary Search, & Linked List node structure code paper meeda practice cheyandi.",
      teluguUnicodeTip = "Stack push/pop, Binary Search, మరియు Linked List నోడ్ కోడ్ పేపర్ మీద ప్రాక్టీస్ చేయండి.",
      offlineCheatSheet =
        """
        CM-304 DSA Through C Cheat Sheet
        - Stack (LIFO): push -> if(top==MAX-1) Overflow else stack[++top]=x;
        - Queue (FIFO): Enqueue at rear, Dequeue at front.
        - Binary Search (Sorted array): O(log n) | Linear Search: O(n).
        - Linked List Node: struct Node { int data; struct Node *next; };
        - BST Traversals: Inorder (L-Root-R gives sorted order!), Preorder (Root-L-R), Postorder (L-R-Root).
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-305",
      title = "Database Management Systems (DBMS)",
      semester = "Sem 3",
      category = "Theory",
      keyUnits = "ER Model, Relational Keys, SQL (DDL/DML), Joins, Normalization (1NF-3NF/BCNF), Transactions (ACID).",
      tenglishTip = "1NF, 2NF, 3NF definitions + small table examples rayandi; SQL queries compulsory exam lo ostayi!",
      teluguUnicodeTip = "1NF, 2NF, 3NF నిర్వచనాలు + చిన్న టేబుల్ ఉదాహరణలు రాయండి; SQL క్వెరీలు పరీక్షలో తప్పకుండా వస్తాయి!",
      offlineCheatSheet =
        """
        CM-305 DBMS Cheat Sheet
        - Keys: Super Key -> Candidate Key -> Primary Key (Unique + NOT NULL), Foreign Key (links tables).
        - DDL: CREATE, ALTER, DROP, TRUNCATE | DML: SELECT, INSERT, UPDATE, DELETE.
        - Normalization: 1NF (atomic values), 2NF (no partial dependency), 3NF (no transitive dependency).
        - ACID Properties: Atomicity, Consistency, Isolation, Durability.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-306 / 307 / 308 / 309",
      title = "Sem 3 Labs: Digital Electronics, DS Through C, DBMS & Multimedia",
      semester = "Sem 3",
      category = "Practical Lab",
      keyUnits = "Logic gate IC verification (7400/7408), C programs for Stack/Queue/Sort, SQL queries & joins, Multimedia editing.",
      tenglishTip = "Lab record neat ga rayandi + viva lo basic definitions (Stack vs Queue, Primary vs Foreign Key) ready ga pettukondi.",
      teluguUnicodeTip = "ల్యాబ్ రికార్డ్ నీట్‌గా రాయండి + వైవాలో ప్రాథమిక నిర్వచనాలు (Stack vs Queue, Primary vs Foreign Key) సిద్ధంగా ఉంచండి.",
      offlineCheatSheet =
        """
        Sem 3 Lab Viva Essentials
        - 7400 = Quad 2-input NAND, 7402 = NOR, 7404 = NOT, 7408 = AND, 7432 = OR, 7486 = XOR.
        - C Pointer: int *p = &a; (*p gives value, p gives address).
        - SQL Sample: SELECT s.name, m.score FROM students s INNER JOIN marks m ON s.roll = m.roll;
        """.trimIndent(),
    ),

    // ==================== 2nd Year - 4th Semester ====================
    C23Subject(
      code = "CM-401",
      title = "Software Engineering",
      semester = "Sem 4",
      category = "Theory",
      keyUnits = "SDLC Models (Waterfall, Agile, Spiral), SRS Document, DFD Diagrams, Testing (Black/White Box).",
      tenglishTip = "SDLC diagrams neat boxes tho draw chesi, Black-box vs White-box testing table lo compare cheyandi.",
      teluguUnicodeTip = "SDLC డయాగ్రమ్స్ నీట్ బాక్సులతో గీసి, Black-box vs White-box టెస్టింగ్ టేబుల్‌లో పోల్చండి.",
      offlineCheatSheet =
        """
        CM-401 Software Engineering Cheat Sheet
        - Waterfall: Sequential phases (Req -> Design -> Code -> Test -> Maintain). Good for fixed requirements.
        - Agile / Scrum: Short Sprints (1-4 weeks), continuous feedback, iterative delivery.
        - SRS (Software Requirements Specification): Functional + Non-functional requirements.
        - Testing Levels: Unit -> Integration -> System -> Acceptance.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-402",
      title = "Web Technologies",
      semester = "Sem 4",
      category = "Theory",
      keyUnits = "HTML5 Semantic Tags, CSS3 Box Model & Flexbox, JavaScript DOM & Events, PHP/Server Basics.",
      tenglishTip = "HTML form tag, CSS box model diagram, & small JS click event function batti chala marks ostayi.",
      teluguUnicodeTip = "HTML ఫారమ్ ట్యాగ్, CSS బాక్స్ మోడల్ డయాగ్రమ్, మరియు చిన్న JS క్లిక్ ఈవెంట్ ఫంక్షన్ వల్ల మంచి మార్కులు వస్తాయి.",
      offlineCheatSheet =
        """
        CM-402 Web Technologies Cheat Sheet
        - HTML5 Structure: <header>, <nav>, <main>, <section>, <footer>.
        - CSS Box Model (inside out): Content -> Padding -> Border -> Margin.
        - Flexbox: display: flex; justify-content: center; align-items: center;
        - JS DOM: document.getElementById('btn').addEventListener('click', () => { ... });
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-403",
      title = "Computer Organization and Microprocessors",
      semester = "Sem 4",
      category = "Theory",
      keyUnits = "CPU Registers, Instruction Cycle, 8086 Architecture & Pin Diagram, Addressing Modes, Memory Hierarchy.",
      tenglishTip = "8086 BIU vs EU block diagram + Addressing modes (Immediate, Register, Direct) easy marks chapters!",
      teluguUnicodeTip = "8086 BIU vs EU బ్లాక్ డయాగ్రమ్ మరియు అడ్రెస్సింగ్ మోడ్స్ (Immediate, Register, Direct) సులభంగా మార్కులు తెస్తాయి!",
      offlineCheatSheet =
        """
        CM-403 COA & 8086 Cheat Sheet
        - 8086 is 16-bit microprocessor with 20-bit address bus (accesses 2^20 = 1 MB memory).
        - Two Units: BIU (Bus Interface Unit - fetches instructions via 6-byte queue) & EU (Execution Unit).
        - General Registers: AX (Accumulator), BX (Base), CX (Counter), DX (Data).
        - Cache Memory sits between CPU & RAM (L1 fastest, smallest -> L2 -> L3 -> RAM).
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-404",
      title = "OOP Through Java",
      semester = "Sem 4",
      category = "Theory",
      keyUnits = "Classes & Objects, Constructors, Inheritance, Polymorphism, Interfaces, Exception Handling, Packages.",
      tenglishTip = "Overloading vs Overriding difference & try-catch-finally example compulsory nerchukondi.",
      teluguUnicodeTip = "Overloading vs Overriding తేడా మరియు try-catch-finally ఉదాహరణ తప్పకుండా నేర్చుకోండి.",
      offlineCheatSheet =
        """
        CM-404 Java OOP Cheat Sheet
        - 4 Pillars: Encapsulation (private fields + getters), Abstraction, Inheritance (extends), Polymorphism.
        - Overloading = same method name, different params (compile-time).
        - Overriding = subclass redefines parent method (runtime).
        - Java supports multiple inheritance ONLY through interfaces (implements A, B).
        - Exception Handling: try { } catch (Exception e) { } finally { /* always runs */ }
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-405",
      title = "Computer Networks and Cyber Security",
      semester = "Sem 4",
      category = "Theory",
      keyUnits = "OSI 7 Layers, TCP/IP Model, IPv4 Addressing & Subnetting, Routing, Firewalls, Cryptography Basics.",
      tenglishTip = "OSI 7 layers order ('All People Seem To Need Data Processing') & protocols table pakka chadivithe pass guarantee!",
      teluguUnicodeTip = "OSI 7 లేయర్స్ క్రమం ('All People Seem To Need Data Processing') మరియు ప్రోటోకాల్స్ టేబుల్ చదివితే పాస్ గ్యారెంటీ!",
      offlineCheatSheet =
        """
        CM-405 Networks & Cyber Security Cheat Sheet
        - OSI 7 Layers (Top->Bottom): Application, Presentation, Session, Transport, Network, Data Link, Physical.
        - Common Ports: HTTP(80), HTTPS(443), SSH(22), FTP(21), DNS(53), SMTP(25).
        - IPv4 Classes: A (1-126), B (128-191), C (192-223). Loopback = 127.0.0.1.
        - CIA Triad: Confidentiality, Integrity, Availability.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-406 / 407 / 408 / 409",
      title = "Sem 4 Labs: Web Tech, Java, English Comm. & Networking Lab",
      semester = "Sem 4",
      category = "Practical Lab",
      keyUnits = "Responsive web pages, Java OOP & exception programs, English JAM/Resume/Mock Interviews, Cisco Packet Tracer & ping/tracert.",
      tenglishTip = "English Comm Lab lo simple self-introduction 5 lines memorise chesi clear ga cheppandi — interview ki use avuthundi!",
      teluguUnicodeTip = "ఇంగ్లీష్ కమ్యూనికేషన్ ల్యాబ్‌లో చిన్న సెల్ఫ్-ఇంట్రడక్షన్ 5 లైన్లు స్పష్టంగా చెప్పడం నేర్చుకోండి — ఇంటర్వ్యూకి ఉపయోగపడుతుంది!",
      offlineCheatSheet =
        """
        Sem 4 Lab & English Viva Prep
        - Networking Commands: ipconfig / ifconfig, ping <host>, tracert / traceroute, netstat.
        - Self Intro Template: "Good morning. I am [Name], a Diploma CME student at Nuzvid Polytechnic. My key skills are Java, SQL, and Web Basics."
        """.trimIndent(),
    ),

    // ==================== Final Year - 5th Semester ====================
    C23Subject(
      code = "CM-501",
      title = "Industrial Management & Entrepreneurship",
      semester = "Sem 5",
      category = "Theory",
      keyUnits = "Management Principles, Leadership, Production & Inventory (EOQ), Quality Control (TQM), Startup & MSME Basics.",
      tenglishTip = "Fayol's 14 principles, Maslow's hierarchy pyramid, & EOQ formula chala scoring topics!",
      teluguUnicodeTip = "Fayol యొక్క 14 సూత్రాలు, Maslow పిరమిడ్, మరియు EOQ ఫార్ములా సులభంగా స్కోర్ చేయగల టాపిక్స్!",
      offlineCheatSheet =
        """
        CM-501 Industrial Management Cheat Sheet
        - Management Functions (POSDC): Planning, Organizing, Staffing, Directing, Controlling.
        - EOQ (Economic Order Quantity) = sqrt((2 * D * Co) / Ch).
        - Quality Tools: ISO 9001, Six Sigma (DMAIC), Total Quality Management (TQM).
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-502",
      title = "Big Data & Cloud Computing",
      semester = "Sem 5",
      category = "Theory",
      keyUnits = "Big Data 5Vs, Hadoop HDFS & MapReduce, Cloud Service Models (IaaS, PaaS, SaaS), Virtualization.",
      tenglishTip = "IaaS vs PaaS vs SaaS real-life pizza analogy tho rayandi; 5Vs of Big Data diagram draw cheyandi.",
      teluguUnicodeTip = "IaaS vs PaaS vs SaaS తేడాలు మరియు Big Data 5Vs (Volume, Velocity, Variety, Veracity, Value) డయాగ్రమ్ గీయండి.",
      offlineCheatSheet =
        """
        CM-502 Big Data & Cloud Cheat Sheet
        - Big Data 5Vs: Volume (size), Velocity (speed), Variety (formats), Veracity (trust), Value.
        - Hadoop Core: HDFS (distributed storage) + MapReduce (parallel processing) + YARN.
        - Cloud Models: IaaS (AWS EC2 - rent infra), PaaS (Firebase/Heroku - run code), SaaS (Gmail/Docs - ready app).
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-503",
      title = "Android Programming",
      semester = "Sem 5",
      category = "Theory",
      keyUnits = "Android Architecture, Activity Lifecycle, Intents, Layouts/Compose, SQLite/Room & RecyclerView.",
      tenglishTip = "Activity Lifecycle 7 callbacks (onCreate -> onStart -> onResume -> onPause -> onStop -> onDestroy) neat flowchart draw cheyandi!",
      teluguUnicodeTip = "Activity Lifecycle 7 కాల్‌బ్యాక్‌లు (onCreate -> onStart -> onResume -> onPause -> onStop -> onDestroy) ఫ్లోచార్ట్ నీట్‌గా గీయండి!",
      offlineCheatSheet =
        """
        CM-503 Android Programming Cheat Sheet
        - Lifecycle: onCreate() -> onStart() -> onResume() [Visible & Active] -> onPause() -> onStop() -> onDestroy().
        - Explicit Intent: startActivity(Intent(this, SecondActivity::class.java))
        - Implicit Intent: Intent(Intent.ACTION_VIEW, Uri.parse("https://..."))
        - Core Components: Activity, Service, BroadcastReceiver, ContentProvider.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-504",
      title = "Internet of Things (IoT)",
      semester = "Sem 5",
      category = "Theory",
      keyUnits = "IoT Architecture, Sensors & Actuators, Arduino / Raspberry Pi, MQTT & CoAP Protocols, Smart Applications.",
      tenglishTip = "Arduino vs Raspberry Pi comparison + Sensor block diagram easy ga marks techukodaniki best!",
      teluguUnicodeTip = "Arduino vs Raspberry Pi పోలిక మరియు సెన్సార్ బ్లాక్ డయాగ్రమ్ సులభంగా మార్కులు తెచ్చుకోవడానికి బెస్ట్!",
      offlineCheatSheet =
        """
        CM-504 IoT Cheat Sheet
        - IoT Flow: Sensors -> Microcontroller (Arduino/ESP32) -> Gateway (Wi-Fi/MQTT) -> Cloud -> Mobile App.
        - Arduino = Microcontroller (real-time hardware control, C/C++).
        - Raspberry Pi = Microcomputer (runs Linux OS, Python, HDMI/camera).
        - MQTT: Lightweight Publish/Subscribe messaging protocol over TCP/IP.
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-505",
      title = "Python Programming",
      semester = "Sem 5",
      category = "Theory",
      keyUnits = "Data Types, Lists/Tuples/Dicts/Sets, Functions, File Handling, OOP in Python, NumPy/Pandas Basics.",
      tenglishTip = "List vs Tuple difference & Dictionary syntax compulsory adugutaru — small 3-line examples rayandi!",
      teluguUnicodeTip = "List vs Tuple తేడా మరియు Dictionary సింటాక్స్ తప్పకుండా అడుగుతారు — చిన్న 3-లైన్ల ఉదాహరణలు రాయండి!",
      offlineCheatSheet =
        """
        CM-505 Python Programming Cheat Sheet
        - List [1, 2, 3] = Mutable (can change) | Tuple (1, 2, 3) = Immutable (cannot change).
        - Set {1, 2} = Unique unordered items | Dict {"name": "Ravi"} = Key-Value pairs.
        - List Comprehension: squares = [x*x for x in range(5)]
        - File Safe Open: with open("notes.txt", "r") as f: data = f.read()
        """.trimIndent(),
    ),
    C23Subject(
      code = "CM-506 / 507 / 508 / 509",
      title = "Sem 5 Labs, Life Skills & Major Project Work",
      semester = "Sem 5",
      category = "Practical Lab",
      keyUnits = "Android App Lab, Python Programming Lab, Life Skills & Soft Skills, Final-Year Mini/Major Project & Documentation.",
      tenglishTip = "Project Work lo mee module em chestundo clearly explain cheyadam nerchukondi — viva & placements lo chala help avuthundi.",
      teluguUnicodeTip = "ప్రాజెక్ట్ వర్క్‌లో మీ మాడ్యూల్ ఏం చేస్తుందో స్పష్టంగా వివరించడం నేర్చుకోండి — వైవా & ప్లేస్‌మెంట్స్‌లో చాలా ఉపయోగపడుతుంది.",
      offlineCheatSheet =
        """
        Sem 5 Project Viva Tips
        1. Problem Statement: What student/real-world issue does your project solve?
        2. Tech Stack: Why did you choose Android / Python / SQL?
        3. Live Demo: Keep 2 sample test inputs ready so demo runs smoothly!
        """.trimIndent(),
    ),

    // ==================== Final Year - 6th Semester ====================
    C23Subject(
      code = "CM-601",
      title = "Industrial Training (6 Months)",
      semester = "Sem 6",
      category = "Industrial Training",
      keyUnits = "6-Month Mandatory Industry Internship / Apprenticeship, Logbook Maintenance, Seminar Presentation & Viva (300 Marks).",
      tenglishTip = "Weekly work logbook miss avvakunda update cheyandi. Company lo Git, testing, leda web/app tasks observe chesi nerchukondi!",
      teluguUnicodeTip = "ప్రతి వారం వర్క్ లాగ్‌బుక్ మిస్ అవ్వకుండా రాయండి. కంపెనీలో Git, టెస్టింగ్, లేదా యాప్ టాస్క్‌లు గమనించి నేర్చుకోండి!",
      offlineCheatSheet =
        """
        CM-601 Industrial Training Checklist
        - Duration: ~6 Months full-time industry exposure.
        - Weekly Diary: Document daily tasks, tools learned, and supervisor sign-off.
        - Final Evaluation: Training Report + PPT Presentation + Viva Voce.
        - Pro Tip: Ask for an Experience/Internship Certificate + LinkedIn recommendation!
        """.trimIndent(),
    ),
  )
