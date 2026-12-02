package com.christmastown.gifts

import org.approvaltests.Approvals
import org.approvaltests.core.Options
import org.approvaltests.namer.NamerWrapper

/** Plumbing, nothing to change here: ApprovalTests (Java) only knows JUnit and TestNG,
  * so this tells it the munit test's name and the folder of its approved files.
  */
trait ApprovalSuite extends munit.FunSuite:
  private var currentTest = ""

  override def beforeEach(context: BeforeEach): Unit =
    currentTest = context.test.name

  def verify(received: String): Unit =
    val name = s"${getClass.getSimpleName}.${currentTest.replace(' ', '_')}"
    val folder = s"src/test/scala/${getClass.getPackageName.replace('.', '/')}"
    Approvals.verify(received, Options().forFile().withNamer(NamerWrapper(() => name, () => folder)))
