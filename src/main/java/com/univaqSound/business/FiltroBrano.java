package com.univaqSound.business;

import com.univaqSound.domain.Brano;

@FunctionalInterface // interfaccia che dichiara solo un meodo astrattio
public interface FiltroBrano {

boolean filtra(Brano brano);

}