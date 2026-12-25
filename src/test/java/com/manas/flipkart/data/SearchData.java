package com.manas.flipkart.data;

import org.testng.annotations.DataProvider;

public final class SearchData {

    private SearchData() {
    }

    /** keyword, first product position, second product position. Add rows to cover more searches. */
    @DataProvider(name = "searches")
    public static Object[][] searches() {
        return new Object[][]{
                {"mobile", 10, 11}
        };
    }
}
