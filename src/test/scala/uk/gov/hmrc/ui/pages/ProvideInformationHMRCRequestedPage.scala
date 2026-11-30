/*
 * Copyright 2023 HM Revenue & Customs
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

package uk.gov.hmrc.ui.pages

import org.openqa.selenium.By
import org.scalatest.matchers.must.Matchers.mustBe
import uk.gov.hmrc.ui.conf.TestConfiguration
import uk.gov.hmrc.ui.driver.BrowserDriver

object ProvideInformationHMRCRequestedPage extends BrowserDriver with BasePage {

  val pageTitle: String =
    "Can you provide the information HMRC has requested? - Share Files Securely with HMRC - GOV.UK"

  override val pageUrl: String = s"${TestConfiguration.url("sdec-customer-frontend").trim}/reply-options"

  private val iCanProvideAllTheInformationRadioButton:      By = By.id("replyOption")
  private val iCanProvideSomeOfTheInformationRadioButton:   By = By.id("replyOption_1")
  private val iCanNotProvideAnyOfTheInformationRadioButton: By = By.id("replyOption_2")
  private val replyOptionErrorTitle:                        By = By.cssSelector(".govuk-error-summary__title")
  private val replyOptionErrorLink:                         By = By.cssSelector("a[href='#replyOption']")

  def iCanProvideAllTheInformation(): Unit =
    selectRadioButton(iCanProvideAllTheInformationRadioButton)

  def iCanProvideSomeOfTheInformation(): Unit =
    selectRadioButton(iCanProvideSomeOfTheInformationRadioButton)

  def iCanNotProvideAnyOfTheInformation(): Unit =
    selectRadioButton(iCanNotProvideAnyOfTheInformationRadioButton)

  def replyOptionErrorTitleText(): String =
    getText(replyOptionErrorTitle).trim

  def assertReplyOptionErrorLinkWithCorrectAttributes(expectedText: String): Unit =
    getText(replyOptionErrorLink) mustBe expectedText
  

}
