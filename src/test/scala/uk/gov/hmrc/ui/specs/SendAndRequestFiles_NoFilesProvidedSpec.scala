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

import org.scalactic.Prettifier.default
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.matchers.must.Matchers.mustBe
import org.scalatest.prop.TableDrivenPropertyChecks
import uk.gov.hmrc.ui.pages.*
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, assertTextOnPage, enterText, getListOfBulletItems}
import uk.gov.hmrc.ui.pages.ThreadReferencePage.clickContinueButton
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class SendAndRequestFiles_NoFilesProvidedSpec extends BaseSpec with TableDrivenPropertyChecks {

  override def beforeEach(): Unit = {
    super.beforeEach()
    forAll(SdecCustomerLoginData.customerLoginDetails) {
      (customerName, customerEmailId, customerNino, threadReferenceNumber) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        And("SDEC customer enters thread reference number on 'Enter the thread reference number' page")
        assertOnPage(ThreadReferencePage.pageUrl, ThreadReferencePage.pageTitle)
        enterText(ThreadReferencePage.threadReferenceTextFieldLocator, threadReferenceNumber)
        clickContinueButton()

        When(
          "SDEC customer view 'Files sent and reply requested' communication details on 'Initial Thread View Page' and attempt to 'reply'"
        )
        assertOnPage(
          SendAndRequestFilesReceivedPage.threadViewPageURL(threadReferenceNumber),
          SendAndRequestFilesReceivedPage.pageTitle
        )

        Then("SDEC customer can view their correct identity details along with corresponding HMRC status")
        SendAndRequestFilesReceivedPage
          .verifyCustomerIdentityDetails(customerName, threadReferenceNumber, "HMRC is waiting for your reply.")

        And("Files requested timeline instruction is displayed correctly with timeline date")
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.filesRequestedTimelineMessage,
          "File(s) sent and reply requested by HMRC"
        )
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.filesRequestedTimelineDate,
          SendAndRequestFilesReceivedPage.expectedFileRequestedDateTimeFourDaysAgo
        )

        And("Files submission deadline instruction is displayed correctly with deadline date")
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.filesSubmissionDeadlineMessage,
          "You must provide the following by " + SendAndRequestFilesReceivedPage.expectedFilesSubmissionDeadline
        )

        And("Helper text block content is displayed correctly")
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.helperTextBoxMessage,
          "If you cannot provide any or all of the file(s) requested, press Reply and select the option which applies to you."
        )

        And("Bullet list of mandatory items are displayed exactly as requested by SDEC user")
        getListOfBulletItems(SendAndRequestFilesReceivedPage.listOfBulletItems) mustBe Seq(
          "Payslip for June 2026",
          "Proof of address"
        )

        And("Messages are displayed exactly as entered by SDEC user")
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.message1BySDECUser,
          "Please provide your payslip for June 2026 and a proof of address."
        )
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.message2BySDECUser,
          "Proof of address can include a range of documents including a recent bank or building society statement, utility bill, Council Tax bill, mortgage statement, P45 or P60, benefit entitlement letter, pension or financial statement, bank account opening letter, or a driving licence showing their current address."
        )

        And("Guideline message displayed correctly")
        assertTextOnPage(
          SendAndRequestFilesReceivedPage.guidelineMessage,
          "Any document provided should clearly show your full name and current address."
        )

        And("Attachment section displays hyperlinks for the files uploaded by SDEC user")
        assertTextOnPage(SendAndRequestFilesReceivedPage.linkForAttachment, "Proof of Address Guidance Sheet.docx")

        And("reply button is enable for SDEC customer to click")
        SendAndRequestFilesReceivedPage.replyButtonClickable()
        SendAndRequestFilesReceivedPage.replyButtonClickable()
        SendAndRequestFilesReceivedPage.replyButtonClickable()

    }
  }
  Feature("'Send And Request File' Journey for selection of 'No, I cannot provide any of the information' option") {

    Scenario(
      "Positive Scenario: SDEC customer 'sends a reply' to SDEC user after reviewing the 'Check Your Answers' page for the selection of 'No, I cannot provide any of the information'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

      And(
        "SDEC customer navigates to 'No files provided' page to view the details of the files requested by SDEC user"
      )
      assertOnPage(
        CanNotProvideInformationPage.pageUrl,
        CanNotProvideInformationPage.pageTitle
      )
      assertTextOnPage(
        CanNotProvideInformationPage.filesRequestedBanner,
        "HMRC asked for the following file(s):"
      )
      getListOfBulletItems(CanNotProvideInformationPage.listOfBulletItems) mustBe Seq(
        "Proof of address",
        "Completed lamp tax form"
      )

      And("SDEC customer entered a reason for being unable to provide requested files by SDEC user")
      enterText(
        CanNotProvideInformationPage.messageTextBox,
        "I have lost my documents and I am therefore unable to provide any of them"
      )
      clickContinueButton()

      When("SDEC customer navigates to 'Check your answers' page to review reply details")
      assertOnPage(CheckYourAnswersForNoFilesProvidedPage.pageUrl, CheckYourAnswersForNoFilesProvidedPage.pageTitle)
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.filesProvidedKey, "File(s) provided")
      assertTextOnPage(
        CheckYourAnswersForNoFilesProvidedPage.filesProvidedValue,
        "No, I cannot provide any of the information"
      )
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.messageToHMRCKey, "Your message to HMRC")
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.messageToHMRCValue, "Example message")

      Then("SDEC customer sends reply by selecting checkbox to confirm the submitted details are correct")
      assertTextOnPage(
        CheckYourAnswersForNoFilesProvidedPage.declarationCheckBoxLabel,
        "I agree the information I have sent is complete and correct to the best of my knowledge and belief."
      )
      CheckYourAnswersForNoFilesProvidedPage.clickDeclarationCheckBox()
      CheckYourAnswersForNoFilesProvidedPage.clickSendReplyButton()

    }

    Scenario(
      "Negative Scenario: SDEC customer can not continue without providing a reason for not providing requested files'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

      And(
        "SDEC customer navigates to 'No files provided' page to view the details of the files requested by SDEC user"
      )
      assertOnPage(
        CanNotProvideInformationPage.pageUrl,
        CanNotProvideInformationPage.pageTitle
      )

      When("SDEC customer clicks 'Continue' without entering a reason for being unable to provide requested files")
      clickContinueButton()

      Then("System displays a validation error prompting the customer to enter a reason for not submitting files")
      assertTextOnPage(
        CanNotProvideInformationPage.validationErrorTitle,
        "There is a problem"
      )
      CanNotProvideInformationPage.validationErrorOnMessage() mustBe "Enter a message"

    }

    Scenario(
      "Negative Scenario: SDEC customer can not send a reply without accepting declaration'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Reply Option' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

      And("SDEC customer entered a reason for being unable to provide requested files by SDEC user")
      enterText(
        CanNotProvideInformationPage.messageTextBox,
        "I have lost my documents and am therefore unable to provide any of them"
      )
      clickContinueButton()

      And("SDEC customer navigates to 'Check your answers' page")
      assertOnPage(CheckYourAnswersForNoFilesProvidedPage.pageUrl, CheckYourAnswersForNoFilesProvidedPage.pageTitle)

      When("SDEC customer sends reply without accepting declaration")
      CheckYourAnswersForNoFilesProvidedPage.clickSendReplyButton()

      Then("System displays a validation error prompting the user to accept the declaration")
      CheckYourAnswersForNoFilesProvidedPage
        .validationErrorOnDeclarationBox() mustBe "Select yes to make your declaration"

    }
  }

}
