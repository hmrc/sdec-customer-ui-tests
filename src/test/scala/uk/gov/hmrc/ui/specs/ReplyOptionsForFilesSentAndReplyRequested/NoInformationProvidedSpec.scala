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
import uk.gov.hmrc.ui.pages.FilesSentAndReplyRequested.{NoInformationProvided_CheckYourAnswersPage, NoInformationProvided_InitialThreadViewPage, NoInformationProvided_NoFilesProvidedPage}
import uk.gov.hmrc.ui.specs.BaseSpec
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class NoInformationProvidedSpec extends BaseSpec with TableDrivenPropertyChecks {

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
        assertTextOnPage(
          NoInformationProvided_InitialThreadViewPage.linkForAttachment,
          "Proof of Address Guidance Sheet.docx"
        )

        And("reply button is enable for SDEC customer to click")
        NoInformationProvided_InitialThreadViewPage.replyButtonEnabled
        NoInformationProvided_InitialThreadViewPage.clickReplyButton()

    }
  }
  Feature(
    "'Send And Request File' Journey for selection of reply option 'No, I cannot provide any of the information'"
  ) {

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
        NoInformationProvided_NoFilesProvidedPage.pageUrl,
        NoInformationProvided_NoFilesProvidedPage.pageTitle
      )
      assertTextOnPage(
        NoInformationProvided_NoFilesProvidedPage.filesRequestedBanner,
        "HMRC asked for the following file(s):"
      )
      getListOfBulletItems(NoInformationProvided_NoFilesProvidedPage.listOfBulletItems) mustBe Seq(
        "Proof of address",
        "Completed lamp tax form"
      )

      And("SDEC customer entered a reason for being unable to provide requested files by SDEC user")
      enterText(
        NoInformationProvided_NoFilesProvidedPage.messageTextBox,
        "I have lost my documents and I am therefore unable to provide any of them"
      )
      clickContinueButton()

      When("SDEC customer navigates to 'Check your answers' page to review reply details")
      assertOnPage(
        NoInformationProvided_CheckYourAnswersPage.pageUrl,
        NoInformationProvided_CheckYourAnswersPage.pageTitle
      )
      assertTextOnPage(NoInformationProvided_CheckYourAnswersPage.filesProvidedKey, "File(s) provided")
      assertTextOnPage(
        NoInformationProvided_CheckYourAnswersPage.filesProvidedValue,
        "No, I cannot provide any of the information"
      )
      assertTextOnPage(NoInformationProvided_CheckYourAnswersPage.messageToHMRCKey, "Your message to HMRC")
      assertTextOnPage(NoInformationProvided_CheckYourAnswersPage.messageToHMRCValue, "Example message")

      Then("SDEC customer sends reply by selecting checkbox to confirm the submitted details are correct")
      assertTextOnPage(
        NoInformationProvided_CheckYourAnswersPage.declarationCheckBoxLabel,
        "I agree the information I have sent is complete and correct to the best of my knowledge and belief."
      )
      NoInformationProvided_CheckYourAnswersPage.clickDeclarationCheckBox()
      NoInformationProvided_CheckYourAnswersPage.clickSendReplyButton()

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
        NoInformationProvided_NoFilesProvidedPage.pageUrl,
        NoInformationProvided_NoFilesProvidedPage.pageTitle
      )

      When("SDEC customer clicks 'Continue' without entering a reason for being unable to provide requested files")
      clickContinueButton()

      Then("System displays a validation error prompting the customer to enter a reason for not submitting files")
      assertTextOnPage(
        NoInformationProvided_NoFilesProvidedPage.validationErrorTitle,
        "There is a problem"
      )
      NoInformationProvided_NoFilesProvidedPage.validationErrorOnMessage() mustBe "Enter a message"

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
        NoInformationProvided_NoFilesProvidedPage.messageTextBox,
        "I have lost my documents and am therefore unable to provide any of them"
      )
      clickContinueButton()

      And("SDEC customer navigates to 'Check your answers' page")
      assertOnPage(
        NoInformationProvided_CheckYourAnswersPage.pageUrl,
        NoInformationProvided_CheckYourAnswersPage.pageTitle
      )

      When("SDEC customer sends reply without accepting declaration")
      NoInformationProvided_CheckYourAnswersPage.clickSendReplyButton()

      Then("System displays a validation error prompting the user to accept the declaration")
      NoInformationProvided_CheckYourAnswersPage
        .validationErrorOnDeclarationBox() mustBe "Select yes to make your declaration"

    }
  }

}
