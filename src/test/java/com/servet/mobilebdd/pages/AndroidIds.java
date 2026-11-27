package com.servet.mobilebdd.pages;

import com.servet.mobilebdd.driver.DriverFactory;

/** My Demo App'in kaynak kimliği öneki; annotation'lar derleme zamanı sabitlerine ihtiyaç duyar. */
final class AndroidIds {

    static final String PREFIX = DriverFactory.APP_PACKAGE + ":id/";

    private AndroidIds() {
    }
}
