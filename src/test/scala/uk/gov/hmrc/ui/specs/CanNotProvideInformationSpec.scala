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

class CanNotProvideInformationSpec extends BaseSpec with TableDrivenPropertyChecks {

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
  Feature("'Capture SDEC customer's reason for not providing requested files") {

    Scenario(
      "SDEC customer explains for not submitting files requested by SDEC user'",
      AcceptanceTests
    ) {

      When(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Can you provide the information HMRC has requested?' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

      And(
        "SDEC customer navigates to 'Can Not Provide Information' page to view the details of the files requested by SDEC user"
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

      Then("SDEC customer entered a reason for the selection on the preceding screen")
      enterText(
        CanNotProvideInformationPage.messageTextBox,
        "I have lost my documents and am therefore unable to provide any of them"
      )

      And("SDEC customer clicks 'continue' button")
      clickContinueButton()

    }

    Scenario(
      "SDEC customer can not continue without providing a reason for not submitting requested files'",
      AcceptanceTests
    ) {

      Given(
        "SDEC customer selects 'No, I cannot provide any of the information' on 'Can you provide the information HMRC has requested?' page"
      )
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()

      And(
        "SDEC customer navigates to 'Can Not Provide Information' page to view the details of the files requested by SDEC user"
      )
      assertOnPage(
        CanNotProvideInformationPage.pageUrl,
        CanNotProvideInformationPage.pageTitle
      )

      When("SDEC customer clicks 'Continue' without entering a reason")
      clickContinueButton()

      Then("System displays a validation error prompting the customer to enter a reason for not submitting files")
      assertTextOnPage(
        CanNotProvideInformationPage.validationErrorTitle,
        "There is a problem"
      )
      CanNotProvideInformationPage.validationErrorOnMessage() mustBe "Enter a message"

    }
  }
}
