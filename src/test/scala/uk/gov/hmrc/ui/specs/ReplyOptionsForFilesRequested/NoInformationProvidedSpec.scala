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

package uk.gov.hmrc.ui.specs.ReplyOptionsForFilesRequested

import org.scalactic.Prettifier.default
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.prop.TableDrivenPropertyChecks
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, assertTextOnPage, enterText, getListOfBulletItems}
import uk.gov.hmrc.ui.pages.EnterThreadReferenceNumberPage.clickContinueButton
import uk.gov.hmrc.ui.specs.BaseSpec
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class NoInformationProvidedSpec extends BaseSpec with TableDrivenPropertyChecks {

  override def beforeEach(): Unit = {
    super.beforeEach()
    forAll(SdecCustomerLoginData.customerLoginDetails) { (customerName, customerEmailId, customerNino, _) =>
      Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
      AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

      And("SDEC customer enters thread reference number on 'Enter the thread reference number' page")
      assertOnPage(EnterThreadReferenceNumberPage.pageUrl, EnterThreadReferenceNumberPage.pageTitle)
      enterText(EnterThreadReferenceNumberPage.threadReferenceTextFieldLocator, "REQ12345678900")
      clickContinueButton()

      When(
        "SDEC customer view 'File(s) requested' communication details on 'Initial Thread View Page' and attempt to 'reply'"
      )
      assertOnPage(
        InitialThreadViewPage.threadViewPageURL("REQ12345678900"),
        InitialThreadViewPage.pageTitle
      )

      Then("SDEC customer can view their correct identity details along with corresponding HMRC status")
      InitialThreadViewPage
        .verifyCustomerIdentityDetails(customerName, "REQ12345678900", "HMRC is waiting for your reply.")

      And("Files requested timeline instruction is displayed correctly with timeline date")
      assertTextOnPage(
        InitialThreadViewPage.filesRequestedTimelineMessage,
        "File(s) requested by HMRC"
      )
      InitialThreadViewPage.getFileRequestedDate should include(
        InitialThreadViewPage.expectedFileRequestedDateTimeFiveDaysAgo
      )

      And("Files submission deadline instruction is displayed correctly with deadline date")
      assertTextOnPage(
        InitialThreadViewPage.filesSubmissionDeadlineMessage,
        "You must provide the following by " + InitialThreadViewPage.expectedFilesSubmissionDeadline
      )

      And("Helper text block content is displayed correctly")
      assertTextOnPage(
        InitialThreadViewPage.helperTextBoxMessage,
        "If you cannot provide any or all of the file(s) requested, press Reply and select the option which applies to you."
      )

      And("Bullet list of mandatory items are displayed exactly as requested by SDEC user")
      getListOfBulletItems(InitialThreadViewPage.listOfBulletItems) mustBe Seq(
        "Payslip for June 2026",
        "Proof of address"
      )

      And("Messages are displayed exactly as entered by SDEC user")
      assertTextOnPage(
        InitialThreadViewPage.message1BySDECUser,
        "Please provide your payslip for June 2026 and a proof of address."
      )
      assertTextOnPage(
        InitialThreadViewPage.message2BySDECUser,
        "Proof of address can include a range of documents including a recent bank or building society statement, utility bill, Council Tax bill, mortgage statement, P45 or P60, benefit entitlement letter, pension or financial statement, bank account opening letter, or a driving licence showing their current address."
      )

      And("Guideline message displayed correctly")
      assertTextOnPage(
        InitialThreadViewPage.guidelineMessage,
        "Any document provided should clearly show your full name and current address."
      )

      And("reply button is enable for SDEC customer to click")
      InitialThreadViewPage.replyButtonEnabled
      InitialThreadViewPage.clickReplyButton()

    }
  }
  Feature(
    "'Send And Request File' Journey for selection of reply option 'No, I cannot provide any of the information'"
  ) {

    Scenario(
      "Positive Scenario: SDEC customer 'sends a reply' to SDEC user after reviewing the 'Check Your Answers' page for the selection of 'No, I cannot provide any of the information'",
      AcceptanceTests
    ) {}

    Scenario(
      "Negative Scenario: SDEC customer can not continue without providing a reason for not providing requested files'",
      AcceptanceTests
    ) {}

    Scenario(
      "Negative Scenario: SDEC customer can not send a reply without accepting declaration'",
      AcceptanceTests
    ) {}
  }

}
