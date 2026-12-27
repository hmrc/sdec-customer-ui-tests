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

package uk.gov.hmrc.ui.specs.ReplyOptionsForFilesSentAndReplyRequested

import org.scalactic.Prettifier.default
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.prop.TableDrivenPropertyChecks
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, assertTextOnPage, enterText, getListOfBulletItems}
import uk.gov.hmrc.ui.pages.EnterThreadReferenceNumberPage.clickContinueButton
import uk.gov.hmrc.ui.pages.FilesSentAndReplyRequested.NoInformationProvided_InitialThreadViewPage
import uk.gov.hmrc.ui.specs.BaseSpec
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class SomeInformationProvidedSpec extends BaseSpec with TableDrivenPropertyChecks {

  // Implementation not done yet

  override def beforeEach(): Unit = {
    super.beforeEach()
    forAll(SdecCustomerLoginData.customerLoginDetails) {
      (customerName, customerEmailId, customerNino, threadReferenceNumber) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        And("SDEC customer enters thread reference number on 'Enter the thread reference number' page")
        assertOnPage(EnterThreadReferenceNumberPage.pageUrl, EnterThreadReferenceNumberPage.pageTitle)
        enterText(EnterThreadReferenceNumberPage.threadReferenceTextFieldLocator, threadReferenceNumber)
        clickContinueButton()

        When(
          "SDEC customer view 'Files sent and reply requested' communication details on 'Initial Thread View Page' and attempt to 'reply'"
        )
        assertOnPage(
          NoInformationProvided_InitialThreadViewPage.threadViewPageURL(threadReferenceNumber),
          NoInformationProvided_InitialThreadViewPage.pageTitle
        )

        Then("SDEC customer can view their correct identity details along with corresponding HMRC status")
        NoInformationProvided_InitialThreadViewPage
          .verifyCustomerIdentityDetails(customerName, threadReferenceNumber, "HMRC is waiting for your reply.")

        And("Files requested timeline instruction is displayed correctly with timeline date")
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.filesRequestedTimelineMessage,
          "File(s) sent and reply requested by HMRC"
        )
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.filesRequestedTimelineDate,
          NoInformationProvided_InitialThreadViewPage.expectedFileRequestedDateTimeFourDaysAgo
        )

        And("Files submission deadline instruction is displayed correctly with deadline date")
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.filesSubmissionDeadlineMessage,
          "You must provide the following by " + NoInformationProvided_InitialThreadViewPage.expectedFilesSubmissionDeadline
        )

        And("Helper text block content is displayed correctly")
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.helperTextBoxMessage,
          "If you cannot provide any or all of the file(s) requested, press Reply and select the option which applies to you."
        )

        And("Bullet list of mandatory items are displayed exactly as requested by SDEC user")
        getListOfBulletItems(NoInformationProvided_InitialThreadViewPage.listOfBulletItems) mustBe Seq(
          "Payslip for June 2026",
          "Proof of address"
        )

        And("Messages are displayed exactly as entered by SDEC user")
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.message1BySDECUser,
          "Please provide your payslip for June 2026 and a proof of address."
        )
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.message2BySDECUser,
          "Proof of address can include a range of documents including a recent bank or building society statement, utility bill, Council Tax bill, mortgage statement, P45 or P60, benefit entitlement letter, pension or financial statement, bank account opening letter, or a driving licence showing their current address."
        )

        And("Guideline message displayed correctly")
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.guidelineMessage,
          "Any document provided should clearly show your full name and current address."
        )

        And("Attachment section displays hyperlinks for the files uploaded by SDEC user")
        assertTextOnPage(NoInformationProvided_InitialThreadViewPage.linkForAttachment, "Proof of Address Guidance Sheet.docx")

        And("reply button is enable for SDEC customer to click")
        NoInformationProvided_InitialThreadViewPage.replyButtonEnabled
        NoInformationProvided_InitialThreadViewPage.clickReplyButton()

    }
  }

  Feature(
    "'Send And Request File' Journey for selection of reply option 'No, I can only provide some of the information'"
  ) {

    Scenario(
      "Positive Scenario: SDEC customer 'sends a reply' to SDEC user after reviewing the 'Check Your Answers' page for the selection of 'No, I can only provide some of the information'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I can only provide some of the information' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()


    }

    Scenario(
      "Negative Scenario: SDEC customer can not continue without providing a reason for not providing requested files'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I can only provide some of the informationn' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()


    }

    Scenario(
      "Negative Scenario: SDEC customer can not send a reply without accepting declaration'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'Yes, I can provide all the information' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

    }
  }

}
