package com.neocaptainnemo.cv.core.model

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe

class ProjectTest :
    ShouldSpec({

        should("build id from name and platform") {
            val project = Project(name = "CV App", platform = Project.PLATFORM_ANDROID)
            project.id shouldBe "CV App_android"
        }

        should("handle null name and platform in id without literal null") {
            Project(name = null, platform = Project.PLATFORM_IOS).id shouldBe "_ios"
            Project(name = "CV App", platform = null).id shouldBe "CV App_"
            Project(name = null, platform = null).id shouldBe "_"
        }
    })
