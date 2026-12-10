
package com.univaqSound.business.impl.ram;

import com.univaqSound.business.LibreriaService;
import com.univaqSound.business.MusicaBusinessFactory;

public class RAMMusicaBusinessFactoryImpl extends MusicaBusinessFactory {

    private LibreriaService libreriaService;

    public RAMMusicaBusinessFactoryImpl() {
        libreriaService = new RAMLibreriaServiceImpl();
    }

    @Override
    public LibreriaService getLibreriaService() {
        return libreriaService;
    }
}
