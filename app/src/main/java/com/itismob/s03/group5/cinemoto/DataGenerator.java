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

    public static ArrayList<Movie> generateMovieData(){
        ArrayList<Movie> tempList = new ArrayList<Movie>();
        tempList.add(twoValidIds);
        tempList.add(buddy);
        tempList.add(godzillaMinusZero);
        tempList.add(peeMak);
        return tempList;
    }
}

