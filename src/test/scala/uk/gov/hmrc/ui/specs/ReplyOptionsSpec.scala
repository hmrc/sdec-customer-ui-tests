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
import org.scalatest.prop.TableDrivenPropertyChecks
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, assertTextOnPage, enterText}
import uk.gov.hmrc.ui.pages.EnterThreadReferenceNumberPage.clickContinueButton
import uk.gov.hmrc.ui.pages.FilesSentAndReplyRequested.NoInformationProvided_InitialThreadViewPage
import uk.gov.hmrc.ui.pages.{AuthWizardPage, EnterThreadReferenceNumberPage, ReplyOptionsPage}
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class ReplyOptionsSpec extends BaseSpec with TableDrivenPropertyChecks {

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

        And("SDEC customer view communication details on 'Thread Details Page' and attempt to 'reply'")
        assertOnPage(
          NoInformationProvided_InitialThreadViewPage.threadViewPageURL(threadReferenceNumber),
          NoInformationProvided_InitialThreadViewPage.pageTitle
        )
        NoInformationProvided_InitialThreadViewPage.clickReplyButton()

    }
  }
  Feature("SDEC customer attempts to 'reply' to a communication received from a SDEC user") {

    Scenario(
      "SDEC customer selects 'Yes, I can provide all the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)

      Then("SDEC customer selects 'Yes, I can provide all the information'")
      ReplyOptionsPage.iCanProvideAllTheInformation()
      clickContinueButton()
    }

    Scenario(
      "SDEC customer selects 'No, I can only provide some of the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)

      Then("SDEC customer selects 'No, I can only provide some of the information'")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.iCanProvideSomeOfTheInformation()
      clickContinueButton()
    }

    Scenario(
      "SDEC customer selects 'No, I cannot provide any of the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)

      Then("SDEC customer selects 'No, I cannot provide any of the information'")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)
      ReplyOptionsPage.selectICannotProvideAnyOfTheInformation()
      clickContinueButton()
    }

    Scenario(
      "System displays an error message when user continues without selecting an option",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ReplyOptionsPage.pageUrl, ReplyOptionsPage.pageTitle)

      And("SDEC customer clicks continue without selecting an option")
      clickContinueButton()

      Then("Reply Option Error link is present with correct text")
      assertTextOnPage(ReplyOptionsPage.replyOptionErrorTitle, "There is a problem")
      assertTextOnPage(ReplyOptionsPage.replyOptionErrorLink, "Select an option to reply")
    }
  }
}
