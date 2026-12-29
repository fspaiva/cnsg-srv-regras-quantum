package br.com.bradesco.util.test;

import org.mockito.BDDMockito;

public final class BDDMockitoFacade {
    private BDDMockitoFacade() {
    }

    public static <T> BDDMockito.BDDMyOngoingStubbing<T> givenMock(T chamada) {
        return BDDMockito.given(chamada);
    }

    public static <T> BDDMockito.Then<T> thenMock(T mock) {
        return BDDMockito.then(mock);
    }
}
