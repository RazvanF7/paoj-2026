package com.pao.laboratory05.playlist;

public record Song(String title, String artist, int durationSeconds) implements Comparable<Song> {


    @Override
    public int compareTo(Song s) {
        return this.title.compareTo(s.title());
    }
}
