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
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, assertTextOnPage, enterText}
import uk.gov.hmrc.ui.pages.ThreadReferencePage.clickContinueButton
import uk.gov.hmrc.ui.pages.{AuthWizardPage, CanNotProvideInformationPage, CheckYourAnswersForNoFilesProvidedPage, ReplyOptionsPage, SendAndRequestFilesReceivedPage, ThreadReferencePage}
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class CheckYourAnswersForNoFilesProvidedSpec extends BaseSpec with TableDrivenPropertyChecks {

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

        And("SDEC customer view communication details on 'Thread Details Page' and attempt to 'reply'")
        assertOnPage(
          SendAndRequestFilesReceivedPage.threadViewPageURL(threadReferenceNumber),
          SendAndRequestFilesReceivedPage.pageTitle
        )
        SendAndRequestFilesReceivedPage.replyButtonClickable()

    }
  }
  Feature("'Check Your Answer Page' displays correct information for the 'Information can not be Provided' option") {

    Scenario(
      "SDEC customer 'sends a reply' to SDEC user after reviewing the 'Check Your Answers' page for the selection of 'No, I cannot provide any of the information'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Can you provide the information HMRC has requested?' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICanNotProvideAnyOfTheInformation()
      clickContinueButton()

      And("SDEC customer entered a reason for the selection on the preceding screen")
      enterText(
        CanNotProvideInformationPage.messageTextBox,
        "I have lost my documents and am therefore unable to provide any of them"
      )
      clickContinueButton()

      When("SDEC customer navigates to 'Check your answers' page")
      assertOnPage(CheckYourAnswersForNoFilesProvidedPage.pageUrl, CheckYourAnswersForNoFilesProvidedPage.pageTitle)

      And("SDEC customer can view correct reply details")
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.filesProvidedKey, "File(s) provided")
      assertTextOnPage(
        CheckYourAnswersForNoFilesProvidedPage.filesProvidedValue,
        "No, I cannot provide any of the information"
      )
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.messageToHMRCKey, "Your message to HMRC")
      assertTextOnPage(CheckYourAnswersForNoFilesProvidedPage.messageToHMRCValue, "Example message")

      Then("SDEC customer selects checkbox to confirm the submitted details are correct")
      assertTextOnPage(
        CheckYourAnswersForNoFilesProvidedPage.declarationCheckBoxLabel,
        "I agree the information I have sent is complete and correct to the best of my knowledge and belief."
      )
      CheckYourAnswersForNoFilesProvidedPage.clickDeclarationCheckBox()

      And("SDEC customer sends reply by selecting checkbox to confirm the submitted details are correct")
      assertTextOnPage(
        CheckYourAnswersForNoFilesProvidedPage.declarationCheckBoxLabel,
        "I agree the information I have sent is complete and correct to the best of my knowledge and belief."
      )
      CheckYourAnswersForNoFilesProvidedPage.clickDeclarationCheckBox()
      CheckYourAnswersForNoFilesProvidedPage.clickSendReplyButton()
    }

    Scenario(
      "SDEC customer can not send a reply without accepting declaration'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Can you provide the information HMRC has requested?' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICanNotProvideAnyOfTheInformation()
      clickContinueButton()

      And("SDEC customer entered a reason for the selection on the preceding screen")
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
