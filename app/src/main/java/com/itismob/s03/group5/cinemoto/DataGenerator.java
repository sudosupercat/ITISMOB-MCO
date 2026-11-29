package com.itismob.s03.group5.cinemoto;

import java.util.ArrayList;

public class DataGenerator {
    private final static Movie twoValidIds = new Movie(R.drawable.poster_two_valid_ids,
            "2 Valid Ids",
            "PG",
            "Drama",
            "1h 33m",
            "Sylvia, a poor farmer, is asked to provide 2 valid IDs to claim the money sent by a relative at the remittance center for the medical treatment of her husband, Ramon, who has severe COPD. But there is a problem: She doesn’t have a single ID. A requirement that looks simple but impossible for someone like her. Against her will, she resorts to a “fixer” to help her secure 2 valid IDs. Weighed down by exhaustion, hunger, and endless lines of bureaucracy, the little money sent to her is nearly drained because of their daily expenses. As the days pass, her husband’s condition declines, and Sylvia’s hope begins to fade. In trying to prove her identity, Sylvia is forced to confront the limits of her faith, her conscience, and her humanity.",
            "Ma-an L. Asuncion-Dagñalan",
            "Joem Bascon, Meryll Soriano, Zaijian Jaranilla, Pokwang (Marietta Subong), Joey Marquez");

    private final static Movie buddy = new Movie(R.drawable.poster_buddy,
            "Buddy",
            "PG",
            "Drama",
            "2h 6m",
            "The film centers on themes of family, forgiveness, and sacrifice. It explores the deep and heavily tested bonds of a family navigating profound heartbreak, unexpected challenges, and the long road toward healing. As past hurts resurface, the characters are forced to confront their mistakes, test their relationships, and find out what it truly means to sacrifice for the ones they love.",
            "Erwin “Lucky” Blanco",
            "Elijah Canlas, Benjie Paras, Shaira Diaz, Empoy Marquez, Elisse Joson, EA Guzman, Michael De Mesa");

    private final static Movie godzillaMinusZero = new Movie(R.drawable.poster_godzilla_minus_zero,
            "Godzilla Minus Zero",
            "PG",
            "Action",
            "2h 15m",
            "War reduced Japan to zero, and Godzilla plunged it into minus. Two years have passed since then, and the country has faced agonizing struggles to achieve recovery and finally reclaim its daily life. Just as humanity managed to cling to a hard-won peace, a new threat strikes, crushing hope in an instant.",
            "Takashi Yamazaki",
            "Minami Hamabe, Ryunosuke Kamiki, Miou Tanaka");

    private final static Movie peeMak = new Movie(R.drawable.poster_pee_mak,
            "Pee Mak",
            "PG",
            "Horror",
            "1h 53m",
            "After serving in the war, Mak invites his four soldier friends to his home. Upon arrival they witness the village terrified of a ghost. The four friends hear rumors that the ghost is Mak's wife Nak.",
            "Victor Villanueva",
            "Wilbert Ross, Bea Binene, Jairus Aquino, TJ Valderrama, Gian Bernardino");

    private final static Movie paradiseLost = new Movie(R.drawable.poster_paradise_lost,
            "Paradise Lost",
            "R13",
            "Drama",
            "1h 40m",
            "A psychological thriller that unfolds when Ryu Sun-woo, a son presumed dead in a school camping bus disappearance nine years ago, miraculously returns alive to his grieving mother, Ryu So-young.",
            "Yeon Sang-ho",
            "Kim Hyun-joo, Bae Hyun-Sung");

    private final static Movie redCrown = new Movie(R.drawable.poster_red_crown,
            "Red Crown",
            "R16",
            "Thriller",
            "1h 53m",
            "Twenty-five beauty queens. One remote compound. One very questionable pageant. As the Queen of the Islands’ 25th anniversary competition descends into chaos, the contestants must navigate alliances, scandals, and deadly eliminations while confronting the absurd lengths people will go to for beauty, fame, and a crown.",
            "Dominic Zapata",
            "Sanya Lopez, Ashley Ortega, Faith da Silva, Shuvee Etrata, Michelle Marquez Dee");

    private final static Movie residentEvil = new Movie(R.drawable.poster_resident_evil,
            "Resident Evil",
            "R16",
            "Horror",
            "1h 36m",
            "From the mind of visionary filmmaker Zach Cregger (Weapons, Barbarian) comes a thrilling — and terrifying — reinvention of the Resident Evil franchise. In an all-new story, Resident Evil follows Bryan, a medical courier who unwittingly finds himself in an action-packed, non-stop race for survival as one fateful, horrifying night collapses around him in chaos.",
            "Zach Cregger",
            "Paul Walter Hauser, Austin Abrams, Zach Cherry");

    private final static Movie streetFighter = new Movie(R.drawable.poster_street_fighter,
            "Street Fighter",
            "PG",
            "Action",
            "2h 1m",
            "Street Fighters Ryu and Ken reunite when Chun-Li recruits them for the World Warrior Tournament. As they face a hidden conspiracy, they must confront each other and their past-or face destruction.",
            "Kitao Sakurai",
            "Noah Centineo, Jason Momoa, Andrew Koji");

    private final static Movie vampireCarnival = new Movie(R.drawable.poster_vampire_carnival,
            "Vampire Carnival",
            "R13",
            "Horror",
            "1h 36m",
            "Haunted by her past, a grieving girl is drawn to a mysterious traveling carnival that arrives in her small town - only to discover an underground world that feeds on despair and demands a costly price for escape.",
            "David Charbonier, Justin Douglas Powell",
            "Nell Verlaque, Jason Isaacs, Kieron Moore");

    private final static Movie whalefall = new Movie(R.drawable.poster_whalefall,
            "Whalefall",
            "PG",
            "Thriller",
            "1h 45m",
            "Following the death of his father, Jay Gardiner goes diving off the central Coast of California in search of his remains, but is swallowed by a massive sperm whale. While trapped inside its belly with only one hour of oxygen left, Jay comes to realize that the hard-earned lessons his father imparted may be the key to his escape.",
            "Brian Duffield",
            "Josh Brolin, Austin Abrams");

    private final static Movie wicker = new Movie(R.drawable.poster_wicker,
            "Wicker",
            "R13",
            "Comedy",
            "1h 45m",
            "WICKER tells the wholly original love story of an ostracized Fisherwoman who commissions a husband to be made by the local Basketmaker. When her Wicker Husband proves more spectacular than she ever imagined, his soulful spirit and unique prowess awaken something inside her, setting off a wave of jealousy, fascination, and upheaval that threatens the very fabric of village life.",
            "Alex Huston Fischer, Eleanor Wilson",
            "Olivia Colman, Elizabeth Debicki, Alexander Skarsgard, Peter Dinklage");

    private final static Cinema cinema1 = new Cinema("SM Manila - Cinema 2", "Regular 2D", "Manila", "NCR", new String[]{"5:00 PM", "6:00 PM", "7:30 PM"});
    private final static Cinema cinema2 = new Cinema("Robinsons Place Manila - Cinema 1", "Regular 2D", "Manila", "NCR", new String[]{"4:00 PM", "6:25 PM"});
    private final static Cinema cinema3 = new Cinema("Ayala Malls Manila Bay - Cinema 5", "A-Max", "Parañaque", "NCR", new String[]{"1:00 PM", "3:30 PM", "7:00 PM"});

    public static ArrayList<Movie> generateMovieData() {
        ArrayList<Movie> tempList = new ArrayList<>();
        tempList.add(twoValidIds);
        tempList.add(buddy);
        tempList.add(godzillaMinusZero);
        tempList.add(peeMak);
        tempList.add(paradiseLost);
        tempList.add(redCrown);
        tempList.add(residentEvil);
        tempList.add(streetFighter);
        tempList.add(vampireCarnival);
        tempList.add(whalefall);
        tempList.add(wicker);
        return tempList;
    }

    public static ArrayList<Cinema> generateCinemaData(int dateIndex) {
        ArrayList<Cinema> tempList = new ArrayList<>();
        switch (dateIndex) {
            case 0: // TODAY
                tempList.add(new Cinema("SM Megamall - Cinema 4", "IMAX", "Mandaluyong", "NCR", new String[]{"11:00 AM", "2:30 PM", "6:00 PM", "9:30 PM"}));
                tempList.add(new Cinema("SM North EDSA - Cinema 1", "4DX", "Quezon City", "NCR", new String[]{"1:00 PM", "4:15 PM", "7:30 PM"}));
                tempList.add(new Cinema("Ayala Malls Glorietta - Cinema 2", "A-Giant", "Makati", "NCR", new String[]{"12:15 PM", "3:45 PM", "7:00 PM"}));
                tempList.add(new Cinema("Robinsons Galleria - Cinema 1", "3D", "Quezon City", "NCR", new String[]{"11:30 AM", "2:45 PM", "6:15 PM"}));
                tempList.add(new Cinema("Shangri-La Plaza - Cinema 1", "IMAX", "Mandaluyong", "NCR", new String[]{"1:00 PM", "5:00 PM", "8:30 PM"}));
                break;
            case 1: // THU 22 OCT
                tempList.add(new Cinema("SM Manila - Cinema 2", "Regular 2D", "Manila", "NCR", new String[]{"1:00 PM", "4:00 PM", "7:00 PM"}));
                tempList.add(new Cinema("Ayala Malls Vertis North - Cinema 3", "ScreenX", "Quezon City", "NCR", new String[]{"12:30 PM", "3:30 PM", "6:30 PM", "9:30 PM"}));
                tempList.add(new Cinema("Robinsons Magnolia - Cinema 2", "Regular 2D", "Quezon City", "NCR", new String[]{"2:00 PM", "5:00 PM", "8:00 PM"}));
                tempList.add(new Cinema("Shangri-La Plaza - Cinema 2", "3D", "Mandaluyong", "NCR", new String[]{"1:30 PM", "4:30 PM", "7:45 PM"}));
                break;
            case 2: // FRI 23 OCT
                tempList.add(new Cinema("SM Megamall - Cinema 1", "IMAX", "Mandaluyong", "NCR", new String[]{"1:30 PM", "4:30 PM", "7:30 PM", "10:15 PM"}));
                tempList.add(new Cinema("Ayala Malls Manila Bay - Cinema 5", "A-Max", "Parañaque", "NCR", new String[]{"1:00 PM", "4:00 PM", "7:15 PM", "10:15 PM"}));
                tempList.add(new Cinema("Robinsons Place Manila - Cinema 1", "Regular 2D", "Manila", "NCR", new String[]{"3:00 PM", "6:00 PM", "9:00 PM"}));
                tempList.add(new Cinema("SM North EDSA - Cinema 2", "A-Giant", "Quezon City", "NCR", new String[]{"12:00 PM", "3:15 PM", "6:45 PM", "9:45 PM"}));
                break;
            case 3: // SAT 24 OCT
                tempList.add(new Cinema("SM Megamall - Cinema 4", "IMAX", "Mandaluyong", "NCR", new String[]{"10:00 AM", "1:00 PM", "4:00 PM", "7:00 PM", "9:45 PM"}));
                tempList.add(new Cinema("Ayala Malls Glorietta - Cinema 1", "4DX", "Makati", "NCR", new String[]{"11:00 AM", "2:00 PM", "5:00 PM", "8:00 PM", "11:00 PM"}));
                tempList.add(new Cinema("Robinsons Galleria - Cinema 2", "ScreenX", "Quezon City", "NCR", new String[]{"11:30 AM", "2:30 PM", "5:30 PM", "8:30 PM", "11:00 PM"}));
                tempList.add(new Cinema("Shangri-La Plaza - Cinema 1", "IMAX", "Mandaluyong", "NCR", new String[]{"10:30 AM", "1:30 PM", "4:30 PM", "7:30 PM", "10:30 PM"}));
                break;
            case 4: // SUN 25 OCT
            default:
                tempList.add(new Cinema("SM North EDSA - Cinema 1", "4DX", "Quezon City", "NCR", new String[]{"11:00 AM", "2:00 PM", "5:00 PM", "8:00 PM"}));
                tempList.add(new Cinema("Ayala Malls Vertis North - Cinema 2", "A-Giant", "Quezon City", "NCR", new String[]{"12:00 PM", "3:00 PM", "6:00 PM", "9:00 PM"}));
                tempList.add(new Cinema("Robinsons Magnolia - Cinema 1", "3D", "Quezon City", "NCR", new String[]{"1:00 PM", "4:00 PM", "7:00 PM", "9:30 PM"}));
                tempList.add(new Cinema("Shangri-La Plaza - Cinema 2", "Regular 2D", "Mandaluyong", "NCR", new String[]{"12:30 PM", "3:30 PM", "6:30 PM", "9:00 PM"}));
                break;
        }

        for (Cinema c : tempList) {
            addCoordinates(c);
        }

        return tempList;
    }

    public static ArrayList<Cinema> generateCinemaData() {
        return generateCinemaData(0);
    }

    public static String[][] generateDateData() {
        return new String[][]{
                {"TODAY", "", ""},
                {"THU", "22", "NOV"},
                {"FRI", "23", "NOV"},
                {"SAT", "24", "NOV"},
                {"SUN", "25", "NOV"}
        };
    }

    public static ArrayList<MovieReview> generateMovieReviewData() {
        ArrayList<MovieReview> tempList = new ArrayList<>();
        tempList.add(new MovieReview(twoValidIds, "Great performance from Vice Ganda. Shows the struggles of being quadruplets and being conyo.", 5, "Reviewed on 25 Dec 2026"));
        tempList.add(new MovieReview(buddy, "Fun movie, iconic lines, oscar-worthy performance by Coco Martin.", 5, "Reviewed on 21 Oct 2026"));
        tempList.add(new MovieReview(godzillaMinusZero, "Thrilling action sequences and incredible visual effects!", 4, "Reviewed on 15 Nov 2026"));
        tempList.add(new MovieReview(peeMak, "Hilarious comedy mixed with spooky moments. Highly recommended!", 5, "Reviewed on 10 Nov 2026"));
        return tempList;
    }

    public static ArrayList<CinemaReview> generateCinemaReviewData() {
        ArrayList<CinemaReview> tempList = new ArrayList<>();
        tempList.add(new CinemaReview(cinema1, "jusq po ang panghe at ang inet, bat di namamaintain toh", 1, "Reviewed on 21 Oct 2026"));
        tempList.add(new CinemaReview(cinema2, "Clean seats, nice sound quality, and fast ticket lines.", 4, "Reviewed on 21 Oct 2026"));
        tempList.add(new CinemaReview(cinema3, "Spacious seats and great screen clarity. Excellent experience!", 5, "Reviewed on 05 Nov 2026"));
        return tempList;
    }

    public static ArrayList<Notification> generateNotificationData() {
        ArrayList<Notification> tempList = new ArrayList<>();
        tempList.add(new Notification("Hello, Love, Baby", "SM Manila - Cinema 2", "December 25, 2026 @ 4:30 PM"));
        tempList.add(new Notification("Praybeyt Benjamin", "Robinsons Place Manila - Cinema 1", "October 21, 2026 @ 7:00 PM"));
        return tempList;
    }

    private static void addCoordinates(Cinema cinema) {
        String name = cinema.getName();

        if (name.contains("SM Manila")) {
            cinema.setCoordinates(14.59121538326894, 120.98393470808267);
        } else if (name.contains("Robinsons Place Manila")) {
            cinema.setCoordinates(14.57675102347809, 120.9837670853229);
        } else if (name.contains("SM Megamall")) {
            cinema.setCoordinates(14.587086544833497, 121.056926631359);
        } else if (name.contains("SM North EDSA")) {
            cinema.setCoordinates(14.658088284097909, 121.02985713137635);
        } else if (name.contains("Ayala Malls Glorietta - Cinema 2")) {
            cinema.setCoordinates(14.551308902170396, 121.02612154984537);
        } else if (name.contains("Robinsons Galleria")) {
            cinema.setCoordinates(14.591900135377514, 121.05969907739382);
        } else if (name.contains("Shangri-La Plaza - Cinema 1")) {
            cinema.setCoordinates(14.580881424849327, 121.05527273914117);
        } else if (name.contains("Vertis North")) {
            cinema.setCoordinates(14.652121446424175, 121.03581159238638);
        } else if (name.contains("Robinsons Magnolia")) {
            cinema.setCoordinates(14.615211175366982, 121.03793237291634);
        }
    }
}