package com.musicplaylist.service;

import com.musicplaylist.model.Song;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SongSearchService {

    // Sort songs by artist name, then by song title
    public List<Song> sortByArtistAndTitle(List<Song> songs) {
        List<Song> result = new ArrayList<>(songs);

        Collections.sort(result, new Comparator<Song>() {
            public int compare(Song s1, Song s2) {
                int artistResult = s1.getArtist()
                        .compareToIgnoreCase(s2.getArtist());

                if (artistResult == 0) {
                    return s1.getTitle()
                            .compareToIgnoreCase(s2.getTitle());
                }

                return artistResult;
            }
        });

        return result;
    }
}
