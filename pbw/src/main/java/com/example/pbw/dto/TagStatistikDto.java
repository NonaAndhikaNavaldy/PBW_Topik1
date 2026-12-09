package com.example.pbw.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter 
@AllArgsConstructor 
public class TagStatistikDto {
    private String namaTag;
    private int jumlahGambar;
    private String persen;
    private int lebarBar;
}
