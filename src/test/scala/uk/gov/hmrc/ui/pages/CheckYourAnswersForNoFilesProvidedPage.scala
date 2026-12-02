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
import org.openqa.selenium.support.ui.ExpectedConditions
import uk.gov.hmrc.ui.conf.TestConfiguration
import uk.gov.hmrc.ui.driver.BrowserDriver

object CheckYourAnswersForNoFilesProvidedPage extends BrowserDriver with BasePage {

  val pageTitle: String =
    "Check your answers - Share Files Securely with HMRC - GOV.UK"

  override val pageUrl: String = s"${TestConfiguration.url("sdec-customer-frontend").trim}/check-answers"

  val filesProvidedKey:         By = By.cssSelector(".govuk-summary-list__row:first-child .govuk-summary-list__key")
  val filesProvidedValue:       By = By.cssSelector(".govuk-summary-list__row:first-child .govuk-summary-list__value")
  val messageToHMRCKey:         By = By.cssSelector(".govuk-summary-list__row:nth-child(2) .govuk-summary-list__key")
  val messageToHMRCValue:       By = By.cssSelector(".govuk-summary-list__row:nth-child(2) .govuk-summary-list__value")
  val declarationCheckBox:      By = By.cssSelector(".govuk-checkboxes__item >input")
  val declarationCheckBoxLabel: By = By.cssSelector(".govuk-checkboxes__item >label")
  val sendReplyButton:          By = By.cssSelector(".govuk-button")
  val validationErrorOnDeclaration: By = By.cssSelector(".govuk-error-message")

  def clickDeclarationCheckBox(): Unit = {
    click(declarationCheckBox)
  }

  def clickSendReplyButton(): Unit =
    fluentWait.until(ExpectedConditions.visibilityOfElementLocated(sendReplyButton)).click()

  def validationErrorOnDeclarationBox(): String =
    getText(validationErrorOnDeclaration).split("\n").last.trim

}
