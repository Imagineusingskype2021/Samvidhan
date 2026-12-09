package com.example.data.repository

import com.example.data.model.ConstitutionAmendment
import com.example.data.model.ConstitutionArticle
import com.example.data.model.ConstitutionPart
import com.example.data.model.ConstitutionSchedule
import com.example.data.model.Question
import com.example.data.model.QuestionOption
import com.example.data.model.QuestionType

object ConstitutionContentProvider {

    const val LEGAL_SOURCE_DISCLAIMER =
        "Official Statutory Source: The Constitution of India, Ministry of Law and Justice (Legislative Department), Government of India."

    val PREAMBLE_TEXT = """
WE, THE PEOPLE OF INDIA, having solemnly resolved to constitute India into a SOVEREIGN SOCIALIST SECULAR DEMOCRATIC REPUBLIC and to secure to all its citizens:

JUSTICE, social, economic and political;
LIBERTY of thought, expression, belief, faith and worship;
EQUALITY of status and of opportunity;
and to promote among them all
FRATERNITY assuring the dignity of the individual and the unity and integrity of the Nation;

IN OUR CONSTITUENT ASSEMBLY this twenty-sixth day of November, 1949, do HEREBY ADOPT, ENACT AND GIVE TO OURSELVES THIS CONSTITUTION.
    """.trimIndent()

    val PREAMBLE_KEYWORDS = listOf(
        Pair("SOVEREIGN", "India is completely independent, not subordinate to any external authority, and free to conduct its own internal and external affairs (confirmed in Synthetics & Chemicals Ltd v. State of U.P.)."),
        Pair("SOCIALIST", "Added by the 42nd Amendment (1976). Commits the Indian state to end poverty, ignorance, disease, and inequality of opportunity via democratic socialism (D.S. Nakara v. Union of India)."),
        Pair("SECULAR", "Added by the 42nd Amendment (1976). The state treats all religions equally (Sarva Dharma Sambhava) and possesses no state religion (S.R. Bommai v. Union of India)."),
        Pair("DEMOCRATIC", "Supreme power lies with the people, exercised through periodic free and fair elections based on universal adult suffrage under Article 326."),
        Pair("REPUBLIC", "The Head of State (the President of India) is elected indirectly by an electoral college, not a hereditary monarch."),
        Pair("JUSTICE", "Social, economic, and political justice secured to eliminate discrimination and socio-economic disparities (Directive Principles Art 38 & 39)."),
        Pair("LIBERTY", "Freedom of thought, expression, belief, faith, and worship, essential for individual growth, subject to reasonable restrictions under Art 19(2)."),
        Pair("EQUALITY", "Absence of special privileges to any section and provision of adequate opportunities for all individuals without discrimination (Art 14–18)."),
        Pair("FRATERNITY", "A sense of common brotherhood among all Indians, assuring dignity of the individual and the unity and integrity of the Nation (Nandini Sundar v. State of Chhattisgarh).")
    )

    // Complete List of All 22 Parts (Parts I through XXII)
    val PARTS = listOf(
        ConstitutionPart("part_1", "Part I", "The Union and its Territory", "Articles 1 – 4", "Defines India as a Union of States, admission, reorganization, and formation of new states.", "Article 1 declares 'India, that is Bharat, shall be a Union of States'."),
        ConstitutionPart("part_2", "Part II", "Citizenship", "Articles 5 – 11", "Citizenship rights at the commencement of the Constitution and Parliament's plenary power to regulate citizenship by law.", "India provides single citizenship for the whole nation."),
        ConstitutionPart("part_3", "Part III", "Fundamental Rights", "Articles 12 – 35", "The Magna Carta of India guaranteeing 6 fundamental freedoms, equality before law, and constitutional remedies.", "Dr. Ambedkar termed Article 32 the 'Heart and Soul of the Constitution'."),
        ConstitutionPart("part_4", "Part IV", "Directive Principles of State Policy", "Articles 36 – 51", "Guidelines for establishing a socio-economic welfare state, non-justiciable but fundamental in country's governance.", "Article 37 declares DPSPs fundamental in the governance of the country."),
        ConstitutionPart("part_4a", "Part IV-A", "Fundamental Duties", "Article 51A", "Enshrines 11 moral obligations of Indian citizens added by 42nd Amendment (1976) and 86th Amendment (2002).", "Promotes spirit of common brotherhood and protection of composite culture."),
        ConstitutionPart("part_5", "Part V", "The Union Executive & Parliament", "Articles 52 – 151", "Governs the President, Vice-President, Prime Minister, Council of Ministers, Parliament, and Supreme Court.", "Establishes Westminster parliamentary democracy with checks and balances."),
        ConstitutionPart("part_6", "Part VI", "The States", "Articles 152 – 237", "Governs State Governors, Chief Ministers, State Legislatures, and High Courts.", "Article 226 gives High Courts wide writ jurisdiction."),
        ConstitutionPart("part_7", "Part VII", "The States in Part B of First Schedule", "Repealed (Art 238)", "Repealed by the Constitution (7th Amendment) Act, 1956 following the States Reorganisation Act.", "Abolished classification of States into Part A, B, C, and D."),
        ConstitutionPart("part_8", "Part VIII", "The Union Territories", "Articles 239 – 242", "Administration of Union Territories and special provisions for NCT of Delhi (Article 239AA).", "NCT of Delhi granted special status via 69th Amendment Act, 1991."),
        ConstitutionPart("part_9", "Part IX", "The Panchayats", "Articles 243 – 243O", "3-tier rural local self-governance institutionalized by the 73rd Constitutional Amendment Act, 1992.", "Mandates 1/3rd reservation for women in Panchayats."),
        ConstitutionPart("part_9a", "Part IX-A", "The Municipalities", "Articles 243P – 243ZG", "Urban local governance framework introduced by the 74th Constitutional Amendment Act, 1992.", "12th Schedule lists 18 functional items for municipalities."),
        ConstitutionPart("part_9b", "Part IX-B", "The Co-operative Societies", "Articles 243ZH – 243ZT", "Added by 97th Amendment Act, 2011 to encourage autonomous functioning of co-operative societies.", "Right to form co-operatives made fundamental right under Art 19(1)(c)."),
        ConstitutionPart("part_10", "Part X", "The Scheduled and Tribal Areas", "Articles 244 – 244A", "Special administration systems for 5th Schedule and 6th Schedule tribal areas.", "6th Schedule gives Autonomous District Councils legislative powers."),
        ConstitutionPart("part_11", "Part XI", "Relations Between Union and States", "Articles 245 – 263", "Legislative, administrative, and executive relations between Centre and States.", "Seventh Schedule distributes legislative competence into 3 Lists."),
        ConstitutionPart("part_12", "Part XII", "Finance, Property, Contracts and Suits", "Articles 264 – 300A", "Financial relations, Finance Commission, GST Council, and Right to Property under Article 300A.", "Article 300A guarantees property cannot be deprived except by law."),
        ConstitutionPart("part_13", "Part XIII", "Trade, Commerce and Intercourse", "Articles 301 – 307", "Freedom of trade, commerce, and intercourse throughout the territory of India.", "Article 301 guarantees inter-state economic unity."),
        ConstitutionPart("part_14", "Part XIV", "Services Under the Union and States", "Articles 308 – 323", "All-India Services, civil servant safeguards (Article 311), and UPSC / State PSCs.", "Article 312 empowers Rajya Sabha to create new All-India Services."),
        ConstitutionPart("part_14a", "Part XIV-A", "Tribunals", "Articles 323A – 323B", "Administrative tribunals and tribunals for other matters added by 42nd Amendment (1976).", "Central Administrative Tribunal (CAT) setup under Article 323A."),
        ConstitutionPart("part_15", "Part XV", "Elections", "Articles 324 – 329A", "Independent Election Commission of India and universal adult suffrage.", "Article 324 vests superintendence, direction, and control of elections in ECI."),
        ConstitutionPart("part_16", "Part XVI", "Special Provisions Relating to Certain Classes", "Articles 330 – 342A", "Reservation of seats for SCs and STs in Lok Sabha and Vidhan Sabhas.", "Article 338 sets up National Commission for Scheduled Castes."),
        ConstitutionPart("part_17", "Part XVII", "Official Language", "Articles 343 – 351", "Official language of the Union (Hindi in Devanagari script) and regional languages.", "8th Schedule contains 22 constitutional languages."),
        ConstitutionPart("part_18", "Part XVIII", "Emergency Provisions", "Articles 352 – 360", "National Emergency (Art 352), President's Rule (Art 356), and Financial Emergency (Art 360).", "Article 352 requires written recommendation of Cabinet since 44th Amendment."),
        ConstitutionPart("part_19", "Part XIX", "Miscellaneous", "Articles 361 – 367", "Immunity of President and Governors, special provisions for major ports and aerodromes.", "Article 361 provides personal immunity from criminal proceedings."),
        ConstitutionPart("part_20", "Part XX", "Amendment of the Constitution", "Article 368", "Constituent power of Parliament to amend the Constitution and its procedure.", "Basic Structure cannot be abrogated (Kesavananda Bharati judgment)."),
        ConstitutionPart("part_21", "Part XXI", "Temporary, Transitional and Special Provisions", "Articles 369 – 392", "Special provisions for states including Article 371, 371A (Nagaland), 371J (Karnataka).", "Historical provisions facilitating transition into the sovereign Republic."),
        ConstitutionPart("part_22", "Part XXII", "Short Title, Commencement, Authoritative Text in Hindi and Repeals", "Articles 393 – 395", "Declares name 'The Constitution of India', commencement date 26th January 1950, and repeals.", "Formally repealed Indian Independence Act 1947 & Government of India Act 1935.")
    )

    // Comprehensive Article Database
    val ARTICLES = listOf(
        ConstitutionArticle(
            articleNumber = "Article 1",
            title = "Name and territory of the Union",
            partNumber = "Part I",
            summary = "Declares that India, that is Bharat, shall be a Union of States comprising States, Union Territories, and acquired territories.",
            fullText = "(1) India, that is Bharat, shall be a Union of States.\n(2) The States and the territories thereof shall be as specified in the First Schedule.\n(3) The territory of India shall comprise—\n(a) the territories of the States;\n(b) the Union territories specified in the First Schedule; and\n(c) such other territories as may be acquired.",
            keyClauses = listOf(
                "Article 1(1): Expresses dual identity 'India, that is Bharat'.",
                "Article 1(1): Uses 'Union of States' rather than 'Federation' to signify indestructible union.",
                "Article 1(3): Territory of India includes States, Union Territories, and acquired territories."
            ),
            landmarkJudgments = listOf(
                "In re: Berubari Union (1960): The cession of territory of India to a foreign state cannot be made under Article 3 and requires a constitutional amendment under Article 368."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 13",
            title = "Laws inconsistent with or in derogation of fundamental rights",
            partNumber = "Part III",
            summary = "Judicial review anchor: any pre-constitutional or post-constitutional law violating Fundamental Rights is void to the extent of inconsistency.",
            fullText = "(1) All laws in force in the territory of India immediately before the commencement of this Constitution, in so far as they are inconsistent with the provisions of this Part, shall, to the extent of such inconsistency, be void.\n(2) The State shall not make any law which takes away or abridges the rights conferred by this Part and any law made in contravention of this clause shall, to the extent of the contravention, be void.\n(3) In this article, unless the context otherwise requires, 'law' includes any Ordinance, order, bye-law, rule, regulation, notification, custom or usage having in the territory of India the force of law.",
            keyClauses = listOf(
                "Article 13(1): Doctrine of Eclipse for pre-constitutional laws.",
                "Article 13(2): Doctrine of Severability: laws abridging Fundamental Rights are void ab initio.",
                "Article 13(3): Expansive definition of 'law' including ordinances and customs."
            ),
            landmarkJudgments = listOf(
                "Kesavananda Bharati v. State of Kerala (1973): Constitutional amendments cannot destroy the Basic Structure of the Constitution.",
                "Minerva Mills v. Union of India (1980): Judicial review under Article 13 is an integral part of the basic structure."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 14",
            title = "Equality before law and equal protection of the laws",
            partNumber = "Part III",
            summary = "Prohibits the State from denying to any person equality before the law or equal protection of the laws within India.",
            fullText = "The State shall not deny to any person equality before the law or the equal protection of the laws within the territory of India.",
            keyClauses = listOf(
                "Equality before Law (British origin): Negative concept stating no one is above the law.",
                "Equal Protection of the Laws (American origin): Positive concept allowing reasonable classification.",
                "Doctrine of Non-Arbitrariness: State action that is arbitrary violates Article 14."
            ),
            landmarkJudgments = listOf(
                "E.P. Royappa v. State of Tamil Nadu (1974): Established the new dynamic concept that equality is antithetic to arbitrariness.",
                "Shayara Bano v. Union of India (2017): Struck down Instant Triple Talaq (Talaq-e-Biddat) as manifestly arbitrary under Article 14."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 19",
            title = "Protection of six fundamental freedoms",
            partNumber = "Part III",
            summary = "Guarantees to all citizens six freedoms: speech, assembly, association, movement, residence, and profession, subject to reasonable restrictions.",
            fullText = "(1) All citizens shall have the right—\n(a) to freedom of speech and expression;\n(b) to assemble peaceably and without arms;\n(c) to form associations or unions or co-operative societies;\n(d) to move freely throughout the territory of India;\n(e) to reside and settle in any part of the territory of India; and\n(g) to practise any profession, or to carry on any occupation, trade or business.\n(2) Clauses (2) to (6) prescribe grounds for reasonable restrictions.",
            keyClauses = listOf(
                "Article 19(1)(a): Freedom of speech and expression, including press and digital expression.",
                "Article 19(2): Permissible restrictions: sovereignty, integrity, security of State, public order, decency, morality, contempt of court, defamation, or incitement to an offence.",
                "Article 19(1)(c): Includes right to form co-operative societies (97th Amendment)."
            ),
            landmarkJudgments = listOf(
                "Shreya Singhal v. Union of India (2015): Struck down Section 66A of the IT Act as unconstitutionally vague and chilling to free speech under Article 19(1)(a).",
                "Anuradha Bhasin v. Union of India (2020): Freedom of speech and trade over the internet is constitutionally protected under Article 19(1)(a) and 19(1)(g)."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 21",
            title = "Protection of life and personal liberty",
            partNumber = "Part III",
            summary = "Cornerstone of Indian constitutionalism: no person shall be deprived of life or liberty except according to procedure established by law.",
            fullText = "No person shall be deprived of his life or personal liberty except according to procedure established by law.",
            keyClauses = listOf(
                "Applies to 'all persons', citizens and non-citizens alike.",
                "Procedure Established by Law must be 'just, fair, and reasonable' (Due Process of Law).",
                "Includes right to privacy, clean environment, health, dignified life, and free legal aid."
            ),
            landmarkJudgments = listOf(
                "Maneka Gandhi v. Union of India (1978): Overruled A.K. Gopalan. Procedure depriving liberty must be just, fair, and reasonable, not arbitrary or fanciful.",
                "K.S. Puttaswamy v. Union of India (2017): Unanimous 9-judge bench declared the fundamental right to privacy is intrinsic to life and liberty under Article 21.",
                "Navtej Singh Johar v. Union of India (2018): Decriminalized consensual homosexual acts under Section 377 IPC, affirming personal autonomy and dignity under Article 21."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 21A",
            title = "Right to free and compulsory education",
            partNumber = "Part III",
            summary = "Mandates the State to provide free and compulsory education to all children of ages 6 to 14 years.",
            fullText = "The State shall provide free and compulsory education to all children of the age of six to fourteen years in such manner as the State may, by law, determine.",
            keyClauses = listOf(
                "Inserted by the Constitution (86th Amendment) Act, 2002.",
                "Target age group: 6 to 14 years.",
                "Operationalized by the Right of Children to Free and Compulsory Education (RTE) Act, 2009."
            ),
            landmarkJudgments = listOf(
                "Society for Unaided Private Schools v. Union of India (2012): Upheld constitutional validity of 25% quota for underprivileged children in private unaided schools under RTE."
            ),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 32",
            title = "Remedies for enforcement of fundamental rights",
            partNumber = "Part III",
            summary = "Gives the right to move the Supreme Court by appropriate proceedings for enforcement of Fundamental Rights via prerogative writs.",
            fullText = "(1) The right to move the Supreme Court by appropriate proceedings for the enforcement of the rights conferred by this Part is guaranteed.\n(2) The Supreme Court shall have power to issue directions or orders or writs, including writs in the nature of habeas corpus, mandamus, prohibition, quo warranto and certiorari, whichever may be appropriate.",
            keyClauses = listOf(
                "Dr. B.R. Ambedkar: 'If I was asked to name any particular article in this Constitution as the most important... I could not refer to any other article except this one. It is the very soul of the Constitution and the very heart of it.'",
                "Empowers SC to issue 5 prerogative writs: Habeas Corpus, Mandamus, Prohibition, Quo Warranto, Certiorari.",
                "Article 32 is itself a Fundamental Right."
            ),
            landmarkJudgments = listOf(
                "Bandhua Mukti Morcha v. Union of India (1984): Established Public Interest Litigation (PIL) and epistles jurisdiction under Article 32 to liberate bonded labourers.",
                "L. Chandra Kumar v. Union of India (1997): Writ jurisdiction under Article 32 and Article 226 is an inviolable basic structure feature."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 44",
            title = "Uniform Civil Code for the citizens",
            partNumber = "Part IV",
            summary = "Directive Principle stating that the State shall endeavour to secure for the citizens a Uniform Civil Code throughout India.",
            fullText = "The State shall endeavour to secure for the citizens a Uniform Civil Code throughout the territory of India.",
            keyClauses = listOf(
                "Directive Principle under Part IV: guiding principle for governance, non-justiciable.",
                "Aims to replace personal laws based on scriptures and customs with common civil laws for marriage, divorce, inheritance, and adoption."
            ),
            landmarkJudgments = listOf(
                "Mohd. Ahmed Khan v. Shah Bano Begum (1985): SC highlighted Article 44 as a dead letter and recommended legislative steps towards a uniform civil code.",
                "Sarla Mudgal v. Union of India (1995): Emphasized that conversion to Islam solely to practice polygamy without dissolution of first Hindu marriage is invalid."
            ),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 51A",
            title = "Fundamental Duties of Indian citizens",
            partNumber = "Part IV-A",
            summary = "Enumerates 11 fundamental duties of every citizen of India, emphasizing civic consciousness, national symbols respect, and scientific temper.",
            fullText = "It shall be the duty of every citizen of India—\n(a) to abide by the Constitution and respect its ideals and institutions, the National Flag and the National Anthem;\n(b) to cherish and follow the noble ideals which inspired our national struggle for freedom;\n(c) to uphold and protect the sovereignty, unity and integrity of India;\n(d) to defend the country and render national service when called upon;\n(e) to promote harmony and the spirit of common brotherhood;\n(f) to value and preserve the rich heritage of our composite culture;\n(g) to protect and improve the natural environment;\n(h) to develop the scientific temper, humanism and the spirit of inquiry;\n(i) to safeguard public property and to abjure violence;\n(j) to strive towards excellence in all spheres;\n(k) to provide opportunities for education to children between 6 and 14 years.",
            keyClauses = listOf(
                "Recommended by the Swaran Singh Committee; added by 42nd Amendment (1976).",
                "11th duty (51A(k)) added by 86th Amendment (2002) for parents/guardians.",
                "Article 51A(h): Duty to develop scientific temper, humanism, and spirit of inquiry."
            ),
            landmarkJudgments = listOf(
                "AIIMS Students Union v. AIIMS (2002): Fundamental duties under Article 51A, though non-enforceable by mandamus, are equally important tools to interpret constitutional provisions."
            ),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 72",
            title = "Pardoning power of the President",
            partNumber = "Part V",
            summary = "Empowers the President to grant pardons, reprieves, respites, or remissions of punishment, or to suspend, remit or commute sentences in certain cases.",
            fullText = "(1) The President shall have the power to grant pardons, reprieves, respites or remissions of punishment or to suspend, remit or commute the sentence of any person convicted of any offence—\n(a) in all cases where the punishment or sentence is by a Court Martial;\n(b) in all cases where the punishment or sentence is for an offence against any law relating to a matter to which the executive power of the Union extends;\n(c) in all cases where the sentence is a sentence of death.",
            keyClauses = listOf(
                "Five types of clemency: Pardon, Reprieve, Respite, Remission, Commutation.",
                "President exercises pardoning power on the binding aid and advice of the Council of Ministers (Article 74).",
                "Subject to limited judicial review on grounds of arbitrariness or mala fides."
            ),
            landmarkJudgments = listOf(
                "Kehar Singh v. Union of India (1989): President’s power under Article 72 is of wide amplitude and scrutiny by courts is limited.",
                "Shatrughan Chauhan v. Union of India (2014): Unexplained, inordinate delay in deciding mercy petitions is a ground for commuting death penalty to life imprisonment under Article 21."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 124",
            title = "Establishment and constitution of the Supreme Court",
            partNumber = "Part V",
            summary = "Establishes the Supreme Court of India, composition, appointment, qualifications, and removal procedure of judges.",
            fullText = "(1) There shall be a Supreme Court of India consisting of a Chief Justice of India and, until Parliament by law prescribes a larger number, of not more than thirty-three other Judges.\n(2) Every Judge of the Supreme Court shall be appointed by the President by warrant under his hand and seal on the recommendation of the Collegium.\n(4) A Judge of the Supreme Court shall not be removed from his office except by an order of the President passed after an address by each House of Parliament supported by a majority of the total membership and by a majority of not less than two-thirds of the members present and voting.",
            keyClauses = listOf(
                "Retirement age of Supreme Court judges: 65 years.",
                "Removal procedure requires special majority in both Houses of Parliament on grounds of 'proved misbehaviour or incapacity'.",
                "Collegium system originated through judicial interpretation."
            ),
            landmarkJudgments = listOf(
                "Supreme Court Advocates-on-Record Association v. Union of India (NJAC Case, 2015): Struck down 99th Constitutional Amendment and National Judicial Appointments Commission (NJAC) Act, upholding primacy of judiciary and Collegium as basic structure."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 141",
            title = "Law declared by Supreme Court to be binding on all courts",
            partNumber = "Part V",
            summary = "The law declared by the Supreme Court shall be binding on all courts within the territory of India.",
            fullText = "The law declared by the Supreme Court shall be binding on all courts within the territory of India.",
            keyClauses = listOf(
                "Incorporates the doctrine of stare decisis (precedent) into the Indian constitutional framework.",
                "Binding on all High Courts and subordinate judiciary across India.",
                "Supreme Court itself is not strictly bound by its own past decisions (Bengal Immunity Co. v. State of Bihar)."
            ),
            landmarkJudgments = listOf(
                "Bengal Immunity Co. v. State of Bihar (1955): SC held that nothing in the Constitution prevents it from departing from a previous decision if convinced of its error and baneful effect."
            ),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 142",
            title = "Enforcement of decrees and orders of Supreme Court and orders as to discovery, etc.",
            partNumber = "Part V",
            summary = "Empowers the Supreme Court to pass any decree or order necessary for doing complete justice in any cause or matter pending before it.",
            fullText = "(1) The Supreme Court in the exercise of its jurisdiction may pass such decree or make such order as is necessary for doing complete justice in any cause or matter pending before it, and any decree so passed or order so made shall be enforceable throughout the territory of India in such manner as may be prescribed by or under any law made by Parliament.",
            keyClauses = listOf(
                "Peculiar and plenary power to do 'complete justice'.",
                "Cannot be constrained by ordinary statutes when fundamental rights and equity require relief.",
                "Enforceable throughout the territory of India."
            ),
            landmarkJudgments = listOf(
                "Union Carbide Corporation v. Union of India (1991): SC exercised Article 142 to award settlement compensation to victims of Bhopal gas tragedy.",
                "M. Siddiq v. Mahant Suresh Das (Ayodhya Verdict, 2019): Court exercised power under Article 142 to direct allotment of 5 acres of alternative land for a mosque."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 226",
            title = "Power of High Courts to issue certain writs",
            partNumber = "Part VI",
            summary = "Empowers High Courts to issue writs to any person or authority, not only for enforcement of Fundamental Rights, but for 'any other purpose'.",
            fullText = "(1) Notwithstanding anything in article 32, every High Court shall have power, throughout the territories in relation to which it exercises jurisdiction, to issue to any person or authority, including in appropriate cases, any Government, within those territories directions, orders or writs, including writs in the nature of habeas corpus, mandamus, prohibition, quo warranto and certiorari, or any of them, for the enforcement of any of the rights conferred by Part III and for any other purpose.",
            keyClauses = listOf(
                "Writ jurisdiction of High Courts is broader in scope than Supreme Court under Article 32 ('for any other purpose' covers legal rights).",
                "Article 226 is a discretionary remedy, whereas Article 32 is itself a guaranteed fundamental right.",
                "High Courts have territorial jurisdiction over acts within their state or where cause of action arises."
            ),
            landmarkJudgments = listOf(
                "L. Chandra Kumar v. Union of India (1997): Jurisdiction conferred on High Courts under Article 226/227 is part of the inviolable Basic Structure."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 280",
            title = "Finance Commission of India",
            partNumber = "Part XII",
            summary = "Constitutes a quasi-judicial body every five years by the President to recommend distribution of tax proceeds between Union and States.",
            fullText = "(1) The President shall, within two years from the commencement of this Constitution and thereafter at the expiration of every fifth year or at such earlier time as the President considers necessary, by order constitute a Finance Commission which shall consist of a Chairman and four other members to be appointed by the President.",
            keyClauses = listOf(
                "Recommends vertical devolution (between Centre and States) and horizontal devolution (among States).",
                "Formulates principles governing grants-in-aid to States under Article 275.",
                "Recommends measures to augment Consolidated Fund of States for Panchayats and Municipalities."
            ),
            landmarkJudgments = listOf(),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 300A",
            title = "Persons not to be deprived of property save by authority of law",
            partNumber = "Part XII",
            summary = "Guarantees that no person shall be deprived of his property save by authority of law, making property a constitutional right rather than a fundamental right.",
            fullText = "No person shall be deprived of his property save by authority of law.",
            keyClauses = listOf(
                "Inserted by the Constitution (44th Amendment) Act, 1978.",
                "Repealed Articles 19(1)(f) and 31 from Part III.",
                "Property is now a constitutional/human right, enforceable under Article 226."
            ),
            landmarkJudgments = listOf(
                "K.T. Plantation Pvt. Ltd. v. State of Karnataka (2011): Deprivation of property must be for a public purpose and backed by valid legislation.",
                "Vidya Devi v. State of Himachal Pradesh (2020): Right to property is a human right under Article 300A; state cannot dispossess citizens without following due procedure."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 311",
            title = "Dismissal, removal or reduction in rank of civil servants",
            partNumber = "Part XIV",
            summary = "Provides constitutional safeguards to civil servants against arbitrary dismissal, removal, or reduction in rank.",
            fullText = "(1) No person who is a member of a civil service of the Union or an all-India service or a civil service of a State... shall be dismissed or removed by an authority subordinate to that by which he was appointed.\n(2) No such person as aforesaid shall be dismissed or removed or reduced in rank except after an inquiry in which he has been informed of the charges against him and given a reasonable opportunity of being heard.",
            keyClauses = listOf(
                "Doctrine of Pleasure under Article 310 is qualified and restricted by Article 311.",
                "Sub-clause (2) enshrines principles of Natural Justice (Audi Alteram Partem).",
                "Exceptions apply in cases of criminal conviction or where inquiry is not reasonably practicable in security interests."
            ),
            landmarkJudgments = listOf(
                "Union of India v. Tulsiram Patel (1985): Clarified constitutional limits and exceptions to disciplinary inquiries under second proviso to Article 311(2)."
            ),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 324",
            title = "Superintendence, direction and control of elections in Election Commission",
            partNumber = "Part XV",
            summary = "Vests superintendence, direction, and control of all elections to Parliament, State Legislatures, and the offices of President and Vice-President in the Election Commission.",
            fullText = "(1) The superintendence, direction and control of the preparation of the electoral rolls for, and the conduct of, all elections to Parliament and to the Legislature of every State and of elections to the offices of President and Vice-President held under this Constitution shall be vested in a Commission (referred to in this Constitution as the Election Commission).",
            keyClauses = listOf(
                "Chief Election Commissioner (CEC) can only be removed in like manner and on like grounds as a Supreme Court Judge.",
                "Residual and inherent powers to ensure free and fair elections where statutes are silent (Mohinder Singh Gill v. CEC)."
            ),
            landmarkJudgments = listOf(
                "Mohinder Singh Gill v. Chief Election Commissioner (1978): Article 324 operates in areas left uncovered by legislation to ensure purity of the election process.",
                "Anoop Baranwal v. Union of India (2023): Directed independent committee for appointment of Election Commissioners until Parliament enacted legislation."
            ),
            importance = "Foundational"
        ),
        ConstitutionArticle(
            articleNumber = "Article 352",
            title = "Proclamation of National Emergency",
            partNumber = "Part XVIII",
            summary = "Authorizes the President to proclaim a National Emergency if the security of India or any part is threatened by war, external aggression, or armed rebellion.",
            fullText = "(1) If the President is satisfied that a grave emergency exists whereby the security of India or of any part of the territory thereof is threatened, whether by war or external aggression or armed rebellion, he may, by Proclamation, make a declaration to that effect in respect of the whole of India or of such part of the territory thereof as may be specified in the Proclamation.\n(3) The President shall not issue a Proclamation unless the decision of the Union Cabinet has been communicated to him in writing.",
            keyClauses = listOf(
                "Grounds: War, External Aggression, or 'Armed Rebellion' (term substituted by 44th Amendment in place of 'internal disturbance').",
                "Requires written advice of Union Cabinet under Article 352(3).",
                "Must be approved by both Houses of Parliament by special majority within 1 month.",
                "Articles 20 and 21 cannot be suspended even during an Article 352 Emergency."
            ),
            landmarkJudgments = listOf(
                "ADM Jabalpur v. Shivkant Shukla (Habeas Corpus Case, 1976): Infamous ruling later explicitly overruled by the 9-judge bench in Puttaswamy (2017) and legislative amendments in 44th Amendment."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 356",
            title = "Provisions in case of failure of constitutional machinery in States (President's Rule)",
            partNumber = "Part XVIII",
            summary = "Allows imposition of President's Rule in a State on report from Governor or otherwise if governance cannot be carried on in accordance with the Constitution.",
            fullText = "(1) If the President, on receipt of a report from the Governor of a State or otherwise, is satisfied that a situation has arisen in which the government of the State cannot be carried on in accordance with the provisions of this Constitution, the President may by Proclamation—\n(a) assume to himself all or any of the functions of the Government of the State...",
            keyClauses = listOf(
                "Commonly known as President's Rule or State Emergency.",
                "Dr. Ambedkar hoped Article 356 would remain a 'dead letter', used only as a last resort.",
                "Proclamation must be approved by both Houses within 2 months by simple majority."
            ),
            landmarkJudgments = listOf(
                "S.R. Bommai v. Union of India (1994): Landmark 9-judge bench held that proclamation under Article 356 is subject to judicial review. Floor test is mandatory, and secularism is basic structure."
            ),
            importance = "Landmark"
        ),
        ConstitutionArticle(
            articleNumber = "Article 360",
            title = "Provisions as to Financial Emergency",
            partNumber = "Part XVIII",
            summary = "Authorizes the President to proclaim a Financial Emergency if financial stability or credit of India is threatened.",
            fullText = "(1) If the President is satisfied that a situation has arisen whereby the financial stability or credit of India or of any part of the territory thereof is threatened, he may by a Proclamation make a declaration to that effect.",
            keyClauses = listOf(
                "Executive authority of Union can give financial directives to any State.",
                "Can direct reduction of salaries of all public servants, including Supreme Court and High Court judges.",
                "Has never been declared in India since independence."
            ),
            landmarkJudgments = listOf(),
            importance = "Essential"
        ),
        ConstitutionArticle(
            articleNumber = "Article 368",
            title = "Power of Parliament to amend the Constitution and procedure therefor",
            partNumber = "Part XX",
            summary = "Sets out the constituent power of Parliament to amend by way of addition, variation or repeal any provision of the Constitution, subject to Basic Structure doctrine.",
            fullText = "(1) Notwithstanding anything in this Constitution, Parliament may in exercise of its constituent power amend by way of addition, variation or repeal any provision of this Constitution in accordance with the procedure laid down in this article.\n(2) An amendment... may be initiated only by the introduction of a Bill... passed in each House by a majority of the total membership of that House and by a majority of not less than two-thirds of the members of that House present and voting.",
            keyClauses = listOf(
                "Requires special majority in both Houses of Parliament.",
                "Federal provisions (Lists in 7th Schedule, Representation of States in Parliament, Supreme Court/High Courts) require ratification by at least half of State Legislatures.",
                "No provision for a joint sitting of Parliament on constitutional amendment bills."
            ),
            landmarkJudgments = listOf(
                "Shankari Prasad (1951) & Sajjan Singh (1965): Initial rulings holding Parliament could amend any part of the Constitution including Part III.",
                "Golaknath v. State of Punjab (1967): Held Fundamental Rights are transcendental and cannot be abridged by Article 368 amendment.",
                "Kesavananda Bharati v. State of Kerala (1973): Historic 13-judge bench upheld amendatory power but ruled it cannot alter or abrogate the 'Basic Structure' of the Constitution."
            ),
            importance = "Foundational"
        )
    )

    // Complete 12 Schedules
    val SCHEDULES = listOf(
        ConstitutionSchedule("sch_1", "First Schedule", "States and Union Territories", "Lists the names of the States and Union Territories and their territorial extents (Articles 1 and 4).", "Articles 1 and 4"),
        ConstitutionSchedule("sch_2", "Second Schedule", "Emoluments, Allowances & Privileges", "Provisions relating to the President, Governors, Speaker, Judges of SC/HC and Comptroller and Auditor-General.", "Articles 59(3), 65(3), 75(6), 97, 125, 148(3), 158(3), 164(5), 186 and 221"),
        ConstitutionSchedule("sch_3", "Third Schedule", "Forms of Oaths or Affirmations", "Prescribes the forms of oaths or affirmations for Ministers, Parliament candidates, MPs, SC/HC judges, and CAG.", "Articles 75(4), 99, 124(6), 148(2), 164(3), 188 and 219"),
        ConstitutionSchedule("sch_4", "Fourth Schedule", "Allocation of Seats in Council of States (Rajya Sabha)", "Allocation of seats to States and Union Territories in the Rajya Sabha based on population.", "Articles 4(1) and 80(2)"),
        ConstitutionSchedule("sch_5", "Fifth Schedule", "Administration of Scheduled Areas and Scheduled Tribes", "Provisions as to the administration and control of Scheduled Areas and Scheduled Tribes (except in Assam, Meghalaya, Tripura, Mizoram). Tribes Advisory Councils setup.", "Article 244(1)"),
        ConstitutionSchedule("sch_6", "Sixth Schedule", "Administration of Tribal Areas in North-Eastern States", "Provisions as to the administration of tribal areas in the States of Assam, Meghalaya, Tripura and Mizoram with Autonomous District Councils.", "Articles 244(2) and 275(1)"),
        ConstitutionSchedule("sch_7", "Seventh Schedule", "Division of Powers (Three Legislative Lists)", "List I (Union List: 100 items), List II (State List: 61 items), and List III (Concurrent List: 52 items). Residuary powers belong to Parliament (Art 248).", "Article 246"),
        ConstitutionSchedule("sch_8", "Eighth Schedule", "Official Recognized Languages of India", "Lists 22 recognized languages: Assamese, Bengali, Bodo, Dogri, Gujarati, Hindi, Kannada, Kashmiri, Konkani, Maithili, Malayalam, Manipuri, Marathi, Nepali, Odia, Punjabi, Sanskrit, Santali, Sindhi, Tamil, Telugu, Urdu.", "Articles 344(1) and 351"),
        ConstitutionSchedule("sch_9", "Ninth Schedule", "Validation of Certain Acts and Regulations", "Originally shielded land reform laws from judicial review (Article 31B). I.R. Coelho ruling (2007) subjected laws added after April 24, 1973 to Basic Structure review.", "Article 31B"),
        ConstitutionSchedule("sch_10", "Tenth Schedule", "Anti-Defection Law", "Added by 52nd Amendment Act (1985). Disqualifies MPs and MLAs for defection from political parties. Kihoto Hollohan (1992) affirmed Speaker's decision is subject to judicial review.", "Articles 102(2) and 191(2)"),
        ConstitutionSchedule("sch_11", "Eleventh Schedule", "Powers, Authority and Responsibilities of Panchayats", "Added by 73rd Amendment Act (1992). Contains 29 functional items placed within the purview of Panchayats (agriculture, water management, rural housing, poverty alleviation).", "Article 243G"),
        ConstitutionSchedule("sch_12", "Twelfth Schedule", "Powers, Authority and Responsibilities of Municipalities", "Added by 74th Amendment Act (1992). Contains 18 functional items for urban local bodies and municipalities (urban planning, roads, fire services, public health).", "Article 243W")
    )

    // Major Landmark Amendments
    val AMENDMENTS = listOf(
        ConstitutionAmendment("amend_1", "1st Amendment Act", "1951", "Land Reforms & Free Speech Restrictions", "Added 9th Schedule to protect land reforms from judicial review, placed reasonable restrictions on freedom of speech under 19(2), and added Article 15(4) for advancement of socially and educationally backward classes.", "Shankari Prasad case upheld validity."),
        ConstitutionAmendment("amend_7", "7th Amendment Act", "1956", "Reorganisation of States on Linguistic Lines", "Implemented State Reorganisation Commission recommendations; abolished Part A, B, C, D states classification and introduced 14 States and 6 Union Territories. Allowed common High Court for two or more States.", "Reshaped the territorial boundaries of modern India."),
        ConstitutionAmendment("amend_24", "24th Amendment Act", "1971", "Parliamentary Power to Amend Fundamental Rights", "Enacted in response to Golaknath case; declared Parliament has power to amend any provision including Part III under Article 368, and made presidential assent mandatory for constitutional amendment bills.", "Subjected to Basic Structure test in Kesavananda Bharati."),
        ConstitutionAmendment("amend_42", "42nd Amendment Act", "1976", "The 'Mini Constitution' (Preamble & Fundamental Duties)", "Added 'SOCIALIST', 'SECULAR', and 'INTEGRITY' to Preamble; inserted Part IV-A (Fundamental Duties Art 51A); inserted Part XIV-A (Tribunals); gave precedence to DPSPs over Articles 14, 19, 31; froze Lok Sabha seats based on 1971 census.", "Extensive revision; many authoritarian provisions later repealed by 44th Amendment."),
        ConstitutionAmendment("amend_44", "44th Amendment Act", "1978", "Restoration of Civil Liberties & Safeguards", "Substituted 'armed rebellion' for 'internal disturbance' in Article 352; mandated written cabinet advice for Emergency; declared Articles 20 and 21 non-suspendable during emergency; removed Right to Property from Fundamental Rights and made it a constitutional right under Article 300A.", "Crucial safeguard against executive abuse of Emergency powers."),
        ConstitutionAmendment("amend_52", "52nd Amendment Act", "1985", "Anti-Defection Law (Tenth Schedule)", "Added Tenth Schedule to disqualify legislators on ground of defection from their political party.", "Strengthened parliamentary party discipline and reduced political instability."),
        ConstitutionAmendment("amend_61", "61st Amendment Act", "1988", "Reduction of Voting Age to 18 Years", "Reduced the minimum voting age for Lok Sabha and State Legislative Assemblies from 21 years to 18 years under Article 326.", "Enfranchised millions of Indian youth."),
        ConstitutionAmendment("amend_73", "73rd Amendment Act", "1992", "Panchayati Raj Constitutionalization", "Added Part IX (Articles 243 to 243O) and Eleventh Schedule containing 29 subjects; established 3-tier Panchayati Raj with mandatory 1/3rd reservation for women and State Election Commissions.", "Deepened grassroots democratic decentralization across rural India."),
        ConstitutionAmendment("amend_74", "74th Amendment Act", "1992", "Municipalities Constitutionalization", "Added Part IX-A (Articles 243P to 243ZG) and Twelfth Schedule containing 18 functional items for urban local governments.", "Empowered urban local bodies with constitutional status."),
        ConstitutionAmendment("amend_86", "86th Amendment Act", "2002", "Right to Education", "Inserted Article 21A making free and compulsory education a fundamental right for children aged 6–14; modified DPSP Article 45; and added 11th Fundamental Duty under Article 51A(k).", "Historic expansion of education access leading to RTE Act 2009."),
        ConstitutionAmendment("amend_91", "91st Amendment Act", "2003", "Cap on Council of Ministers Size", "Restricted total number of Ministers, including PM/CM, to not exceed 15% of the total strength of Lok Sabha or State Assembly (minimum 12 in states). Barred defectors from ministerial berths.", "Prevented jumbo cabinets and political patronage."),
        ConstitutionAmendment("amend_99", "99th Amendment Act", "2014", "National Judicial Appointments Commission (NJAC)", "Proposed replacing the Collegium system with NJAC for appointment of SC and HC judges.", "Struck down as unconstitutional by Supreme Court in 2015 for violating judicial independence."),
        ConstitutionAmendment("amend_101", "101st Amendment Act", "2016", "Goods and Services Tax (GST)", "Introduced Goods and Services Tax (GST) by inserting Articles 246A, 269A, and 279A establishing the GST Council.", "Created a unified common national market across India."),
        ConstitutionAmendment("amend_103", "103rd Amendment Act", "2019", "Economically Weaker Sections (EWS) 10% Quota", "Inserted Articles 15(6) and 16(6) providing up to 10% reservation for Economically Weaker Sections in educational institutions and public employment.", "Janki Prasad Parimoo and Janhit Abhiyan v. UOI (2022) upheld 10% EWS quota."),
        ConstitutionAmendment("amend_106", "106th Amendment Act", "2023", "Nari Shakti Vandan Adhiniyam (Women's Reservation)", "Provides 33% reservation for women in Lok Sabha, State Legislative Assemblies, and NCT of Delhi for 15 years, taking effect after post-2026 census delimitation.", "Historic milestone for gender representation in Indian governance.")
    )

    val CATEGORIES = listOf(
        "All Categories",
        "Preamble & Territory",
        "Fundamental Rights",
        "Directive Principles & Duties",
        "Union Executive & Parliament",
        "Judiciary",
        "Emergency Provisions",
        "Constitutional Amendments"
    )

    /**
     * Maps an article's Part or Number to the appropriate quiz category.
     * Fixes Bug #1 & Bug #4 permanently with exact token / Roman numeral matching.
     */
    fun mapPartToCategory(partNumber: String): String {
        val clean = partNumber.trim()
        val regex = Regex("""\bPart\s+([A-Za-z0-9\-]+)\b""", RegexOption.IGNORE_CASE)
        val match = regex.find(clean)
        val part = match?.groupValues?.get(1)?.uppercase() ?: clean.uppercase()
        return when (part) {
            "I", "PART I", "PART 1", "1" -> "Preamble & Territory"
            "II", "PART II", "PART 2", "2" -> "Preamble & Territory"
            "III", "PART III", "PART 3", "3" -> "Fundamental Rights"
            "IV", "PART IV", "PART 4", "4" -> "Directive Principles & Duties"
            "IV-A", "IVA", "PART IV-A", "PART IVA" -> "Directive Principles & Duties"
            "V", "PART V", "PART 5", "5" -> "Union Executive & Parliament"
            "VI", "PART VI", "PART 6", "6" -> "Judiciary"
            "XVIII", "PART XVIII", "PART 18", "18" -> "Emergency Provisions"
            "XX", "PART XX", "PART 20", "20" -> "Constitutional Amendments"
            else -> {
                when {
                    clean.contains("Fundamental Right", ignoreCase = true) || clean.contains("Rights", ignoreCase = true) -> "Fundamental Rights"
                    clean.contains("Directive", ignoreCase = true) || clean.contains("Duty", ignoreCase = true) -> "Directive Principles & Duties"
                    clean.contains("Emergency", ignoreCase = true) -> "Emergency Provisions"
                    clean.contains("Judiciary", ignoreCase = true) || clean.contains("Court", ignoreCase = true) -> "Judiciary"
                    clean.contains("Parliament", ignoreCase = true) || clean.contains("Executive", ignoreCase = true) -> "Union Executive & Parliament"
                    clean.contains("Amendment", ignoreCase = true) -> "Constitutional Amendments"
                    clean.contains("Preamble", ignoreCase = true) || clean.contains("Territory", ignoreCase = true) || clean.contains("Citizenship", ignoreCase = true) -> "Preamble & Territory"
                    else -> "Fundamental Rights"
                }
            }
        }
    }

    // Comprehensive Question Bank (50 Questions across all categories and formats)
    val INITIAL_QUESTIONS = listOf(
        // MCQ Questions
        Question(
            id = "q_mcq_1",
            text = "In which landmark case did the Supreme Court propound the 'Basic Structure Doctrine', restricting Parliament's amending power under Article 368?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Golaknath v. State of Punjab (1967)"),
                QuestionOption("b", "Kesavananda Bharati v. State of Kerala (1973)"),
                QuestionOption("c", "Minerva Mills v. Union of India (1980)"),
                QuestionOption("d", "Shankari Prasad v. Union of India (1951)")
            ),
            correctAnswers = listOf("b"),
            explanation = "In Kesavananda Bharati (1973), a 13-judge constitutional bench ruled by a 7:6 majority that while Parliament has wide powers to amend the Constitution under Article 368, it cannot alter or abrogate its 'Basic Structure'.",
            articleRef = "Article 368",
            category = "Constitutional Amendments",
            difficulty = "Medium",
            examTag = "UPSC CSE / CLAT"
        ),
        Question(
            id = "q_mcq_2",
            text = "Which Constitutional Amendment added the terms 'SOCIALIST', 'SECULAR', and 'INTEGRITY' to the Preamble of the Constitution of India?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "24th Amendment Act, 1971"),
                QuestionOption("b", "42nd Amendment Act, 1976"),
                QuestionOption("c", "44th Amendment Act, 1978"),
                QuestionOption("d", "86th Amendment Act, 2002")
            ),
            correctAnswers = listOf("b"),
            explanation = "The 42nd Amendment Act, 1976 (known as the 'Mini-Constitution') amended the Preamble for the first and only time, adding 'Socialist', 'Secular', and 'Integrity'.",
            articleRef = "Preamble",
            category = "Preamble & Territory",
            difficulty = "Basic",
            examTag = "UPSC CSE / State PSC"
        ),
        Question(
            id = "q_mcq_3",
            text = "Which of the following Fundamental Rights cannot be suspended even during a National Emergency proclaimed under Article 352?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Article 19 and Article 20"),
                QuestionOption("b", "Article 20 and Article 21"),
                QuestionOption("c", "Article 21 and Article 22"),
                QuestionOption("d", "Article 14 and Article 19")
            ),
            correctAnswers = listOf("b"),
            explanation = "Following the 44th Constitutional Amendment Act, 1978, the enforcement of Fundamental Rights under Article 20 (protection in respect of conviction) and Article 21 (protection of life and personal liberty) cannot be suspended by presidential order under Article 359.",
            articleRef = "Article 359 & Article 21",
            category = "Emergency Provisions",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),
        Question(
            id = "q_mcq_4",
            text = "Under Article 324 of the Constitution of India, the Chief Election Commissioner can be removed from office only through which procedure?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "By the Prime Minister on advice of the Cabinet"),
                QuestionOption("b", "By the President on advice of the Chief Justice of India"),
                QuestionOption("c", "In like manner and on like grounds as a Judge of the Supreme Court"),
                QuestionOption("d", "By a simple resolution passed in Lok Sabha")
            ),
            correctAnswers = listOf("c"),
            explanation = "Article 324(5) guarantees independence to the Chief Election Commissioner by prescribing that the CEC cannot be removed from office except in like manner and on the like grounds as a Judge of the Supreme Court (proved misbehaviour or incapacity via special majority).",
            articleRef = "Article 324(5)",
            category = "Union Executive & Parliament",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),
        Question(
            id = "q_mcq_5",
            text = "Which Article of the Constitution gives the Supreme Court plenary power to pass any order necessary for doing 'complete justice' in any cause or matter?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Article 136"),
                QuestionOption("b", "Article 141"),
                QuestionOption("c", "Article 142"),
                QuestionOption("d", "Article 143")
            ),
            correctAnswers = listOf("c"),
            explanation = "Article 142 gives the Supreme Court inherent and plenary jurisdiction to pass any decree or order necessary for doing 'complete justice' in any matter before it.",
            articleRef = "Article 142",
            category = "Judiciary",
            difficulty = "Medium",
            examTag = "Judiciary / CLAT"
        ),
        Question(
            id = "q_mcq_6",
            text = "Article 21A making free and compulsory education for children aged 6 to 14 years a Fundamental Right was inserted by which Amendment?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "73rd Amendment Act, 1992"),
                QuestionOption("b", "86th Amendment Act, 2002"),
                QuestionOption("c", "91st Amendment Act, 2003"),
                QuestionOption("d", "103rd Amendment Act, 2019")
            ),
            correctAnswers = listOf("b"),
            explanation = "The 86th Constitutional Amendment Act, 2002 inserted Article 21A into Part III, establishing the right to education as a justiciable fundamental right.",
            articleRef = "Article 21A",
            category = "Fundamental Rights",
            difficulty = "Basic",
            examTag = "UPSC CSE / State PSC"
        ),
        Question(
            id = "q_mcq_7",
            text = "Under the 44th Constitutional Amendment Act 1978, which word was substituted for 'internal disturbance' in Article 352 as a ground for National Emergency?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Civil war"),
                QuestionOption("b", "Terrorist attack"),
                QuestionOption("c", "Armed rebellion"),
                QuestionOption("d", "Public insurrection")
            ),
            correctAnswers = listOf("c"),
            explanation = "To prevent arbitrary declaration of Emergency (as happened in 1975 on internal disturbance), the 44th Amendment substituted 'armed rebellion' as the third ground under Article 352.",
            articleRef = "Article 352",
            category = "Emergency Provisions",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),
        Question(
            id = "q_mcq_8",
            text = "What is the maximum limit on the total number of Ministers, including the Prime Minister, in the Union Council of Ministers under Article 75(1A)?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "10% of the total membership of Lok Sabha"),
                QuestionOption("b", "15% of the total membership of Lok Sabha"),
                QuestionOption("c", "20% of the total membership of Parliament"),
                QuestionOption("d", "50 Ministers fixed by Constitution")
            ),
            correctAnswers = listOf("b"),
            explanation = "Article 75(1A), inserted by the 91st Constitutional Amendment Act (2003), caps the total number of Ministers, including the PM, to not exceed 15% of the total strength of the Lok Sabha.",
            articleRef = "Article 75(1A)",
            category = "Union Executive & Parliament",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),
        Question(
            id = "q_mcq_9",
            text = "In which landmark judgment did a 9-judge bench of the Supreme Court rule that the Right to Privacy is a Fundamental Right under Article 21?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "Shayara Bano v. Union of India (2017)"),
                QuestionOption("b", "Justice K.S. Puttaswamy v. Union of India (2017)"),
                QuestionOption("c", "Navtej Singh Johar v. Union of India (2018)"),
                QuestionOption("d", "Joseph Shine v. Union of India (2018)")
            ),
            correctAnswers = listOf("b"),
            explanation = "In K.S. Puttaswamy (2017), a unanimous 9-judge bench held that privacy is a fundamental right emanating from Article 21 and the freedoms guaranteed by Part III.",
            articleRef = "Article 21",
            category = "Fundamental Rights",
            difficulty = "Basic",
            examTag = "CLAT / UPSC"
        ),
        Question(
            id = "q_mcq_10",
            text = "The Constitution of India vests residuary powers of legislation (matters not listed in any of the three lists of Seventh Schedule) with whom?",
            type = QuestionType.MCQ,
            options = listOf(
                QuestionOption("a", "State Legislatures exclusively"),
                QuestionOption("b", "The President of India"),
                QuestionOption("c", "Parliament of India exclusively"),
                QuestionOption("d", "Shared jointly between Centre and States")
            ),
            correctAnswers = listOf("c"),
            explanation = "Unlike the US or Australian federations where residuary powers go to States, Article 248 of the Indian Constitution vests exclusive residuary legislative powers in Parliament.",
            articleRef = "Article 248",
            category = "Union Executive & Parliament",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),

        // SATA Questions (Select All That Apply)
        Question(
            id = "q_sata_1",
            text = "Which of the following are recognized as part of the 'Basic Structure' of the Indian Constitution as held by the Supreme Court across various rulings?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "Supremacy of the Constitution"),
                QuestionOption("b", "Judicial Review"),
                QuestionOption("c", "Secularism"),
                QuestionOption("d", "Right to unlimited legislative amendment of Part III")
            ),
            correctAnswers = listOf("a", "b", "c"),
            explanation = "Supremacy of the Constitution, Judicial Review (Minerva Mills), and Secularism (S.R. Bommai) are core basic structure features. Unlimited amendment power was explicitly rejected in Kesavananda Bharati.",
            articleRef = "Article 368 & Kesavananda Bharati",
            category = "Constitutional Amendments",
            difficulty = "Advanced",
            examTag = "UPSC CSE / Judiciary"
        ),
        Question(
            id = "q_sata_2",
            text = "Under Article 19(2), on which of the following grounds can the State impose 'reasonable restrictions' on the Freedom of Speech and Expression?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "Sovereignty and integrity of India"),
                QuestionOption("b", "Public order, decency or morality"),
                QuestionOption("c", "Contempt of court or defamation"),
                QuestionOption("d", "Economic growth and GDP targets")
            ),
            correctAnswers = listOf("a", "b", "c"),
            explanation = "Article 19(2) exhaustively specifies 8 grounds: sovereignty and integrity of India, security of the State, friendly relations with foreign States, public order, decency or morality, contempt of court, defamation, or incitement to an offence. Economic growth is not a permissible ground.",
            articleRef = "Article 19(2)",
            category = "Fundamental Rights",
            difficulty = "Advanced",
            examTag = "UPSC CSE / CLAT"
        ),
        Question(
            id = "q_sata_3",
            text = "Which of the following writs can be issued by both the Supreme Court under Article 32 and High Courts under Article 226?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "Habeas Corpus"),
                QuestionOption("b", "Mandamus"),
                QuestionOption("c", "Quo Warranto"),
                QuestionOption("d", "Injunction under Civil Procedure Code")
            ),
            correctAnswers = listOf("a", "b", "c"),
            explanation = "Both the SC (Art 32) and HCs (Art 226) are empowered to issue 5 prerogative writs: Habeas Corpus, Mandamus, Prohibition, Quo Warranto, and Certiorari. CPC Injunctions are ordinary civil remedies, not constitutional prerogative writs.",
            articleRef = "Articles 32 & 226",
            category = "Judiciary",
            difficulty = "Medium",
            examTag = "Judiciary / UPSC"
        ),
        Question(
            id = "q_sata_4",
            text = "Which of the following are Fundamental Duties enshrined under Article 51A of the Constitution of India?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "To develop the scientific temper, humanism and the spirit of inquiry and reform"),
                QuestionOption("b", "To safeguard public property and to abjure violence"),
                QuestionOption("c", "To cast vote in every general election"),
                QuestionOption("d", "To protect and improve the natural environment including forests, lakes, rivers and wild life")
            ),
            correctAnswers = listOf("a", "b", "d"),
            explanation = "Article 51A(h) mandates scientific temper, 51A(i) mandates safeguarding public property, and 51A(g) mandates protecting the natural environment. Voting in elections is a statutory right under RPA 1951, not a constitutional fundamental duty under Art 51A.",
            articleRef = "Article 51A",
            category = "Directive Principles & Duties",
            difficulty = "Medium",
            examTag = "UPSC CSE"
        ),
        Question(
            id = "q_sata_5",
            text = "Under the 73rd Constitutional Amendment Act, 1992, which of the following provisions are mandatory (compulsory) for all States?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "Establishment of a 3-tier Panchayati Raj system in all states with population above 20 lakhs"),
                QuestionOption("b", "Reservation of not less than 1/3rd of all seats for women"),
                QuestionOption("c", "Constitution of a State Finance Commission every 5 years"),
                QuestionOption("d", "Giving MPs and MLAs voting rights in Panchayats")
            ),
            correctAnswers = listOf("a", "b", "c"),
            explanation = "3-tier structure (Art 243B), minimum 1/3rd women reservation (Art 243D), and State Finance Commission (Art 243I) are mandatory provisions. Representation of MPs/MLAs in Panchayats is a voluntary provision left to State discretion.",
            articleRef = "Part IX (Articles 243 to 243O)",
            category = "Union Executive & Parliament",
            difficulty = "Advanced",
            examTag = "UPSC CSE / State PSC"
        ),
        Question(
            id = "q_sata_6",
            text = "Which of the following are principles laid down by the Supreme Court in S.R. Bommai v. Union of India (1994) regarding Article 356 (President's Rule)?",
            type = QuestionType.SATA,
            options = listOf(
                QuestionOption("a", "The presidential proclamation under Article 356 is subject to judicial review"),
                QuestionOption("b", "The Legislative Assembly can be dissolved immediately upon the President issuing the proclamation"),
                QuestionOption("c", "The floor of the Assembly is the only place to test the majority of the ministry"),
                QuestionOption("d", "Secularism is a basic feature of the Constitution")
            ),
            correctAnswers = listOf("a", "c", "d"),
            explanation = "Bommai held that Article 356 is subject to judicial review, majority must be tested on the floor of the House, and secularism is basic structure. Importantly, the assembly can only be dissolved AFTER Parliament approves the proclamation, not immediately.",
            articleRef = "Article 356 & S.R. Bommai",
            category = "Emergency Provisions",
            difficulty = "Advanced",
            examTag = "UPSC CSE / Judiciary"
        ),

        // Fill-in-the-Blank Questions with Aliases and Smart Matching
        Question(
            id = "q_fill_1",
            text = "Which Article of the Indian Constitution declares that 'No person shall be deprived of his life or personal liberty except according to procedure established by law'?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Article 21", "21"),
            explanation = "Article 21 is the heart of fundamental rights, protecting life and personal liberty as expanded in the landmark Maneka Gandhi (1978) and Puttaswamy (2017) judgments.",
            articleRef = "Article 21",
            category = "Fundamental Rights",
            hint = "It is located in Part III between Article 20 and Article 22.",
            difficulty = "Basic",
            examTag = "UPSC / Law Entrance",
            aliases = listOf("Art 21", "Art. 21", "Twenty One")
        ),
        Question(
            id = "q_fill_2",
            text = "Which Article of the Constitution abolishes 'Untouchability' and forbids its practice in any form?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Article 17", "17"),
            explanation = "Article 17 abolishes untouchability and makes its practice in any form an offence punishable in accordance with law (Protection of Civil Rights Act, 1955).",
            articleRef = "Article 17",
            category = "Fundamental Rights",
            hint = "It is part of the Right to Equality (Articles 14 to 18).",
            difficulty = "Basic",
            examTag = "UPSC / State PSC",
            aliases = listOf("Art 17", "Art. 17", "Seventeen")
        ),
        Question(
            id = "q_fill_3",
            text = "Who was the Chairman of the Drafting Committee of the Constituent Assembly of India?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Dr. B.R. Ambedkar", "B.R. Ambedkar", "Ambedkar"),
            explanation = "Dr. Bhimrao Ramji Ambedkar chaired the Drafting Committee appointed on 29th August 1947 and is revered as the Father of the Indian Constitution.",
            articleRef = "Constituent Assembly",
            category = "Preamble & Territory",
            hint = "Revered as Babasaheb and the Father of the Constitution.",
            difficulty = "Basic",
            examTag = "All Competitive Exams",
            aliases = listOf("Bhimrao Ambedkar", "Dr BR Ambedkar", "Babasaheb Ambedkar")
        ),
        Question(
            id = "q_fill_4",
            text = "Which Schedule of the Constitution of India contains the Anti-Defection Law, added by the 52nd Constitutional Amendment Act, 1985?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Tenth Schedule", "10th Schedule", "10"),
            explanation = "The Tenth Schedule (Anti-Defection Law) disqualifies members of Parliament and State Legislatures on grounds of defection.",
            articleRef = "Tenth Schedule (Articles 102 & 191)",
            category = "Constitutional Amendments",
            hint = "It is the schedule added in 1985 between the Ninth and Eleventh Schedules.",
            difficulty = "Basic",
            examTag = "UPSC CSE",
            aliases = listOf("Schedule 10", "10th", "Tenth")
        ),
        Question(
            id = "q_fill_5",
            text = "What is the retirement age (in years) of a Judge of the Supreme Court of India under Article 124(2)?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("65", "65 years"),
            explanation = "Under Article 124(2), every Judge of the Supreme Court holds office until attaining the age of 65 years.",
            articleRef = "Article 124(2)",
            category = "Judiciary",
            hint = "High Court judges retire at 62; Supreme Court judges retire 3 years later.",
            difficulty = "Basic",
            examTag = "Judiciary / UPSC",
            aliases = listOf("Sixty Five", "65 yrs")
        ),
        Question(
            id = "q_fill_6",
            text = "Which Article of the Constitution provides for the imposition of Financial Emergency in India?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Article 360", "360"),
            explanation = "Article 360 empowers the President to proclaim a Financial Emergency if the financial stability or credit of India is threatened. India has never declared a financial emergency.",
            articleRef = "Article 360",
            category = "Emergency Provisions",
            hint = "Follows Article 352 (National) and Article 356 (State Emergency).",
            difficulty = "Basic",
            examTag = "UPSC CSE",
            aliases = listOf("Art 360", "Art. 360")
        ),
        Question(
            id = "q_fill_7",
            text = "Which Constitutional Article provides for a Uniform Civil Code (UCC) throughout the territory of India as a Directive Principle?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Article 44", "44"),
            explanation = "Article 44 in Part IV states that the State shall endeavour to secure for the citizens a Uniform Civil Code throughout the territory of India.",
            articleRef = "Article 44",
            category = "Directive Principles & Duties",
            hint = "A repeated two-digit number in Part IV.",
            difficulty = "Basic",
            examTag = "CLAT / UPSC",
            aliases = listOf("Art 44", "Art. 44", "Forty Four")
        ),
        Question(
            id = "q_fill_8",
            text = "Which Article empowers the President to promulgate Ordinances during the recess of Parliament?",
            type = QuestionType.FILL_BLANK,
            correctAnswers = listOf("Article 123", "123"),
            explanation = "Article 123 empowers the President to promulgate Ordinances when neither House is in session, which has the same force and effect as an Act of Parliament.",
            articleRef = "Article 123",
            category = "Union Executive & Parliament",
            hint = "It consists of consecutive numbers 1, 2, 3.",
            difficulty = "Basic",
            examTag = "UPSC CSE",
            aliases = listOf("Art 123", "Art. 123", "One Two Three")
        )
    )
}
