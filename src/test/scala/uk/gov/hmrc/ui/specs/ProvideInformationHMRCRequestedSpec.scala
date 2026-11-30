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
import uk.gov.hmrc.ui.pages.AuthWizardPage.{assertOnPage, continue}
import uk.gov.hmrc.ui.pages.{AuthWizardPage, ProvideInformationHMRCRequestedPage, SendAndRequestFilesReceivedPage, ThreadReferencePage}
import uk.gov.hmrc.ui.specs.tags.AcceptanceTests
import uk.gov.hmrc.ui.testData.SdecCustomerLoginData

import scala.language.postfixOps

class ProvideInformationHMRCRequestedSpec extends BaseSpec with TableDrivenPropertyChecks {

  override def beforeEach(): Unit = {
    super.beforeEach()
    forAll(SdecCustomerLoginData.customerLoginDetails) {
      (customerName, customerEmailId, customerNino, threadReferenceNumber) =>
        Given("SDEC customer successfully navigates to sdec service page through 'Authority Wizard Page'")
        AuthWizardPage.loginAsSdecCustomer(customerName, customerEmailId, customerNino)

        And("SDEC customer enters thread reference number on 'Enter the thread reference number' page")
        assertOnPage(ThreadReferencePage.pageUrl, ThreadReferencePage.pageTitle)
        ThreadReferencePage.enterThreadReference(threadReferenceNumber)

        And("SDEC customer view communication details on 'Thread Details Page' and attempt to 'reply'")
        assertOnPage(
          SendAndRequestFilesReceivedPage.threadViewPageURL(threadReferenceNumber),
          SendAndRequestFilesReceivedPage.pageTitle
        )
        SendAndRequestFilesReceivedPage.replyButtonClickable()

    }
  }
  Feature("SDEC customer attempts to 'reply' to a communication received from a SDEC user") {

    Scenario(
      "SDEC customer selects 'Yes, I can provide all the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)

      Then("SDEC customer selects 'Yes, I can provide all the information'")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)
      ProvideInformationHMRCRequestedPage.iCanProvideAllTheInformation()
      continue()
    }

    Scenario(
      "SDEC customer selects 'No, I can only provide some of the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)

      Then("SDEC customer selects 'No, I can only provide some of the information'")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)
      ProvideInformationHMRCRequestedPage.iCanProvideSomeOfTheInformation()
      continue()
    }

    Scenario(
      "SDEC customer selects 'No, I cannot provide any of the information' in response to the SDEC User's request",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)

      Then("SDEC customer selects 'No, I cannot provide any of the information'")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)
      ProvideInformationHMRCRequestedPage.iCanNotProvideAnyOfTheInformation()
      continue()
    }

    Scenario(
      "System displays an error message when user continues without selecting an option",
      AcceptanceTests
    ) {

      When("SDEC customer navigates to 'Can you provide the information HMRC has requested?' page")
      assertOnPage(ProvideInformationHMRCRequestedPage.pageUrl, ProvideInformationHMRCRequestedPage.pageTitle)

      And("SDEC customer clicks continue without selecting an option")
      continue()

      Then("Reply Option Error link is present with correct text")
      ProvideInformationHMRCRequestedPage.replyOptionErrorTitleText() mustBe "There is a problem"
      ProvideInformationHMRCRequestedPage.assertReplyOptionErrorLinkWithCorrectAttributes(
        "Select an option to reply"
      )
    }
  }
}
