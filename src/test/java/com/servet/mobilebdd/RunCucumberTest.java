package com.servet.mobilebdd;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * mvn test için giriş noktası: src/test/resources/features altındaki her .feature dosyasını çalıştırır.
 * failIfNoTests kapalıdır; böylece her senaryoyu eleyen -Dgroups=unit, suite'i başarısız yapmaz.
 */
@Suite(failIfNoTests = false)
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
class RunCucumberTest {
}
