/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.specs

import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.prop.TableDrivenPropertyChecks
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, enterText}
import uk.gov.hmrc.ui.pages.EnterThreadReferenceNumberPage.clickContinueButton
import uk.gov.hmrc.ui.pages.{AuthWizardPage, EnterThreadReferenceNumberPage}
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

class EnterThreadReferenceNumberSpec extends BaseSpec with TableDrivenPropertyChecks {

  Feature("Thread Reference Page") {

    Scenario("SDEC customer enters valid thread reference number", AcceptanceTests) {
      forAll(SdecCustomerLoginData.customerLoginDetails) {
        (customerName, customerEmailId, customerNino, threadReferenceNumber) =>
          Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
          AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

          When("SDEC customer navigates to 'Enter the thread reference number' page")
          assertOnPage(EnterThreadReferenceNumberPage.pageUrl, EnterThreadReferenceNumberPage.pageTitle)

          Then("SDEC customer enters thread reference number on 'Enter the thread reference number' page")
          enterText(EnterThreadReferenceNumberPage.threadReferenceTextFieldLocator, threadReferenceNumber)
          clickContinueButton()
      }
    }

    Scenario("Empty field validation of Thread Reference Numbery", AcceptanceTests) {
      forAll(SdecCustomerLoginData.customerLoginDetails) { (customerName, customerEmailId, customerNino, _) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        When("SDEC customer clicks Continue without entering a value")
        EnterThreadReferenceNumberPage.clickContinueButton()

        Then("System displays an error summary at the top of the page")
        EnterThreadReferenceNumberPage.getErrorTitleText shouldBe "There is a problem"

        And("""System displays an error message "Enter the thread reference number"""")
        EnterThreadReferenceNumberPage.getFirstErrorMessage shouldBe "Enter the thread reference number"
        EnterThreadReferenceNumberPage.getSecondErrorMessage  should include("Enter the thread reference number")
      }
    }

    Scenario("Invalid Format Thread Reference Number Validation - 'ABCD'", AcceptanceTests) {
      forAll(SdecCustomerLoginData.customerLoginDetails) { (customerName, customerEmailId, customerNino, _) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        When("SDEC customer navigates to 'Enter the thread reference number' page")
        assertOnPage(EnterThreadReferenceNumberPage.pageUrl, EnterThreadReferenceNumberPage.pageTitle)

        When("the user provides invalid format thread reference number and clicks Continue")
        enterText(EnterThreadReferenceNumberPage.threadReferenceTextFieldLocator, "ABCD")
        clickContinueButton()

        Then("System displays an error summary at the top of the page")
        EnterThreadReferenceNumberPage.getErrorTitleText shouldBe "There is a problem"

        And(
          "System displays the error message - Enter a valid thread reference number"
        )
        EnterThreadReferenceNumberPage.getFirstErrorMessage shouldBe
          "Enter a valid thread reference number"
        EnterThreadReferenceNumberPage.getSecondErrorMessage should include
        "Enter a valid thread reference number"
      }

    }

    Scenario("Invalid Format Thread Reference Number Validation- 'BCD$%&cv'", AcceptanceTests) {
      forAll(SdecCustomerLoginData.customerLoginDetails) { (customerName, customerEmailId, customerNino, _) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        When("SDEC customer navigates to 'Enter the thread reference number' page")
        assertOnPage(EnterThreadReferenceNumberPage.pageUrl, EnterThreadReferenceNumberPage.pageTitle)

        When("the user provides invalid format thread reference number and clicks Continue")
        enterText(EnterThreadReferenceNumberPage.threadReferenceTextFieldLocator, "ABCD$%&cv")
        clickContinueButton()

        Then("System displays an error summary at the top of the page")
        EnterThreadReferenceNumberPage.getErrorTitleText shouldBe "There is a problem"

        And(
          "System displays the error message - Enter a valid thread reference number"
        )
        EnterThreadReferenceNumberPage.getFirstErrorMessage shouldBe
          "Enter a valid thread reference number"
        EnterThreadReferenceNumberPage.getSecondErrorMessage should include
        "Enter a valid thread reference number"
      }

    }

  }

}
