@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.motion.luminousEnergyBorder
import io.github.raghavsatyadev.library.support.components.COPY_BUTTON_CORNER
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.copyMatchKey
import io.github.raghavsatyadev.library.support.components.matchLocationKey
import io.github.raghavsatyadev.library.support.components.matchStatusKey
import io.github.raghavsatyadev.library.support.components.matchTimingsKey
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamNameKey
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.components.teamStatusKey
import io.github.raghavsatyadev.library.support.extensions.serializer.SerializationExtensions.toKotlinObject
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getMatchTimings
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getTeamOvers
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getTeamRunsAndWickets
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.copy_match_record
import scus.composeapp.generated.resources.delete_match_record
import scus.composeapp.generated.resources.ic_copy
import scus.composeapp.generated.resources.ic_delete

@LightPreview
@DarkPreview
@Composable
fun MatchRecordItemPreview() {
  AppTheme(darkTheme = false) {
    val matchRecord = getSampleMatchRecord(1)
    val properties = MatchRecordProperties.rememberMatchRecordProperties()
    MatchRecordItem(
      matchRecord = matchRecord,
      properties = properties,
      onCopyClick = {},
      onDeleteClick = {},
      onMatchClick = {},
      modifier =
        Modifier.padding(vertical = 8.dp, horizontal = 16.dp).fillMaxWidth().wrapContentHeight(),
    )
  }
}

@Composable
fun MatchRecordItem(
  modifier: Modifier,
  matchRecord: MatchRecord,
  properties: MatchRecordProperties,
  onCopyClick: (MatchRecord) -> Unit,
  onDeleteClick: (MatchRecord) -> Unit,
  onMatchClick: (MatchRecord) -> Unit,
) {
  val motion = MaterialTheme.motionScheme
  val copyShape =
    RoundedCornerShape(
      topStartPercent = 50,
      bottomStartPercent = 50,
      topEndPercent = 15,
      bottomEndPercent = 15,
    )
  val deleteShape =
    RoundedCornerShape(
      topStartPercent = 15,
      bottomStartPercent = 15,
      topEndPercent = 50,
      bottomEndPercent = 50,
    )
  val isLiveMatch = matchRecord.status == MatchStatus.IN_PROGRESS
  Card(
    onClick = { onMatchClick(matchRecord) },
    modifier =
      modifier.luminousEnergyBorder(
        active = isLiveMatch,
        shape = MaterialTheme.shapes.large,
        seed = MaterialTheme.colorScheme.primary,
      ),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    elevation = CardDefaults.cardElevation(),
  ) {
    // The size animates inside the card: animateContentSize clips to its bounds, and on the card
    // itself it would cut off the card's elevation shadow.
    ConstraintLayout(
      modifier =
        Modifier.animateContentSize(motion.defaultSpatialSpec())
          .fillMaxWidth()
          .wrapContentHeight()
          .padding(16.dp)
    ) {
      val midVerticalGuideLine = createGuidelineFromStart(0.5f)
      val (
        txtCombinedStatus,
        txtTeam1Name,
        txtTeam1Status,
        txtTeam2Name,
        txtTeam2Status,
        txtTeam1Score,
        txtTeam2Score,
        txtMatchLocation,
        txtMatchDuration,
        btnCopy,
        btnDelete,
        separatorTeam,
      ) = createRefs()

      createHorizontalChain(btnCopy, btnDelete, chainStyle = ChainStyle.Packed)

      var team1Status = ""
      var team2Status = ""
      var team1Tone = StatusTone.Neutral
      var team2Tone = StatusTone.Neutral
      var combinedStatus = ""
      var combinedTone = StatusTone.Neutral
      var shouldShowCombined: Boolean

      when (matchRecord.status) {
        MatchStatus.TEAM_1_WON -> {
          team1Status = properties.won
          team2Status = properties.lost
          team1Tone = StatusTone.Positive
          team2Tone = StatusTone.Negative
          shouldShowCombined = false
        }
        MatchStatus.TEAM_2_WON -> {
          team1Status = properties.lost
          team2Status = properties.won
          team1Tone = StatusTone.Negative
          team2Tone = StatusTone.Positive
          shouldShowCombined = false
        }
        MatchStatus.DRAW -> {
          shouldShowCombined = true
          combinedStatus = properties.draw
          combinedTone = StatusTone.Neutral
        }
        MatchStatus.NOT_STARTED -> {
          shouldShowCombined = true
          combinedStatus = properties.notStarted
          combinedTone = StatusTone.Neutral
        }
        MatchStatus.IN_PROGRESS -> {
          shouldShowCombined = true
          combinedStatus = properties.inProgress
          combinedTone = StatusTone.Active
        }
      }

      val statusBarrier =
        createBottomBarrier(txtCombinedStatus, txtTeam1Status, txtTeam2Status, margin = 8.dp)
      val teamBarrier = createTopBarrier(txtTeam1Name, txtTeam2Name, txtTeam1Status, txtTeam2Status)
      // The taller of the two scores, so a wrapped one pushes the divider and location down.
      val scoreBarrier = createBottomBarrier(txtTeam1Score, txtTeam2Score)
      Spacer(
        modifier =
          Modifier.constrainAs(separatorTeam) {
              start.linkTo(parent.start)
              end.linkTo(parent.end)
              top.linkTo(teamBarrier)
              bottom.linkTo(scoreBarrier)
              width = Dimension.value(1.dp)
              height = Dimension.fillToConstraints
            }
            .background(MaterialTheme.colorScheme.outlineVariant)
      )
      val combineStatusVisibility =
        if (shouldShowCombined) {
          Visibility.Visible
        } else {
          Visibility.Gone
        }
      val separateStatusVisibility =
        if (shouldShowCombined) {
          Visibility.Gone
        } else {
          Visibility.Visible
        }
      StatusPill(
        text = combinedStatus,
        tone = combinedTone,
        modifier =
          // A draw's pill flies to the result screen's pill, an unfinished match's to the scoring
          // screen's.
          Modifier.then(
              when {
                !shouldShowCombined -> Modifier
                matchRecord.status == MatchStatus.DRAW ->
                  Modifier.sharedContent(teamStatusKey(matchRecord.matchRecordId, true))
                else -> Modifier.sharedContent(matchStatusKey(matchRecord.matchRecordId))
              }
            )
            .constrainAs(txtCombinedStatus) {
              start.linkTo(parent.start)
              end.linkTo(parent.end)
              top.linkTo(parent.top)
              visibility = combineStatusVisibility
            }
            // A live match's pill keeps the calm glow of a running innings.
            .luminousEnergyBorder(
              active = combinedTone == StatusTone.Active,
              shape = MaterialTheme.shapes.small,
              seed = MaterialTheme.colorScheme.primary,
              strokeWidth = 1.25.dp,
            ),
      )
      StatusPill(
        text = team1Status,
        tone = team1Tone,
        modifier =
          // Hidden on a draw, where the combined pill carries the key.
          Modifier.then(
              if (shouldShowCombined) Modifier
              else Modifier.sharedContent(teamStatusKey(matchRecord.matchRecordId, true))
            )
            .constrainAs(txtTeam1Status) {
              start.linkTo(parent.start)
              end.linkTo(midVerticalGuideLine)
              top.linkTo(txtCombinedStatus.bottom)
              visibility = separateStatusVisibility
            },
      )
      StatusPill(
        text = team2Status,
        tone = team2Tone,
        modifier =
          // Hidden on a draw, where the combined pill carries the key.
          Modifier.then(
              if (shouldShowCombined) Modifier
              else Modifier.sharedContent(teamStatusKey(matchRecord.matchRecordId, false))
            )
            .constrainAs(txtTeam2Status) {
              end.linkTo(parent.end)
              start.linkTo(midVerticalGuideLine)
              top.linkTo(txtCombinedStatus.bottom)
              visibility = separateStatusVisibility
            },
      )

      Text(
        text = matchRecord.team1Detail.teamName,
        modifier =
          Modifier.sharedContent(teamNameKey(matchRecord.matchRecordId, true)).constrainAs(
            txtTeam1Name
          ) {
            start.linkTo(parent.start, 8.dp)
            end.linkTo(midVerticalGuideLine, 8.dp)
            top.linkTo(statusBarrier)
            // Wraps within its half rather than running into the other team's name.
            width = Dimension.preferredWrapContent
          },
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleSmall,
        textAlign = TextAlign.Center,
      )
      Text(
        text = matchRecord.team2Detail.teamName,
        modifier =
          Modifier.sharedContent(teamNameKey(matchRecord.matchRecordId, false)).constrainAs(
            txtTeam2Name
          ) {
            start.linkTo(midVerticalGuideLine, 8.dp)
            end.linkTo(parent.end, 8.dp)
            top.linkTo(statusBarrier)
            // Wraps within its half rather than running into the other team's name.
            width = Dimension.preferredWrapContent
          },
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleSmall,
        textAlign = TextAlign.Center,
      )
      TeamScore(
        matchId = matchRecord.matchRecordId,
        team1 = true,
        runsAndWickets = matchRecord.getTeamRunsAndWickets(true),
        overs = matchRecord.getTeamOvers(true),
        modifier =
          Modifier.constrainAs(txtTeam1Score) {
            start.linkTo(parent.start, 8.dp)
            end.linkTo(midVerticalGuideLine, 8.dp)
            top.linkTo(txtTeam1Name.bottom)
            width = Dimension.preferredWrapContent
          },
      )
      TeamScore(
        matchId = matchRecord.matchRecordId,
        team1 = false,
        runsAndWickets = matchRecord.getTeamRunsAndWickets(false),
        overs = matchRecord.getTeamOvers(false),
        modifier =
          Modifier.constrainAs(txtTeam2Score) {
            start.linkTo(midVerticalGuideLine, 8.dp)
            end.linkTo(parent.end, 8.dp)
            top.linkTo(txtTeam2Name.bottom)
            width = Dimension.preferredWrapContent
          },
      )
      Text(
        text = matchRecord.location,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier =
          Modifier.sharedContent(matchLocationKey(matchRecord.matchRecordId)).constrainAs(
            txtMatchLocation
          ) {
            linkTo(start = parent.start, end = parent.end, bias = 0f)
            top.linkTo(scoreBarrier, 10.dp)
            width = Dimension.preferredWrapContent
          },
      )
      Text(
        text = matchRecord.getMatchTimings(),
        style = MaterialTheme.typography.bodyMedium,
        modifier =
          Modifier.sharedContent(matchTimingsKey(matchRecord.matchRecordId)).constrainAs(
            txtMatchDuration
          ) {
            linkTo(start = parent.start, end = parent.end, bias = 0f)
            top.linkTo(txtMatchLocation.bottom)
            width = Dimension.preferredWrapContent
          },
      )
      val actionButtonSize =
        IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)
      val copyLabel = stringResource(Res.string.copy_match_record)
      IconTooltip(
        text = copyLabel,
        modifier = Modifier.constrainAs(btnCopy) { top.linkTo(txtMatchDuration.bottom, 10.dp) },
      ) {
        FilledTonalIconButton(
          onClick = { onCopyClick(matchRecord) },
          shapes =
            IconButtonDefaults.shapes(shape = copyShape, pressedShape = MaterialTheme.shapes.small),
          modifier =
            // A copy opens the create screen, which grows out of this button.
            Modifier.size(actionButtonSize)
              .sharedContainer(
                copyMatchKey(matchRecord.matchRecordId),
                corner = COPY_BUTTON_CORNER,
              ),
        ) {
          Icon(
            painter = painterResource(Res.drawable.ic_copy),
            contentDescription = copyLabel,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      val deleteLabel = stringResource(Res.string.delete_match_record)
      IconTooltip(
        text = deleteLabel,
        modifier =
          Modifier.constrainAs(btnDelete) {
            top.linkTo(txtMatchDuration.bottom, 10.dp)
            start.linkTo(btnCopy.end, margin = ButtonGroupDefaults.ConnectedSpaceBetween)
          },
      ) {
        FilledTonalIconButton(
          onClick = { onDeleteClick(matchRecord) },
          modifier = Modifier.size(actionButtonSize),
          shapes =
            IconButtonDefaults.shapes(
              shape = deleteShape,
              pressedShape = MaterialTheme.shapes.small,
            ),
          colors =
            IconButtonDefaults.filledTonalIconButtonColors(
              containerColor = MaterialTheme.colorScheme.errorContainer,
              contentColor = MaterialTheme.colorScheme.onErrorContainer,
            ),
        ) {
          Icon(
            painter = painterResource(Res.drawable.ic_delete),
            contentDescription = deleteLabel,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

/**
 * A team's score and its overs as two pieces, so each flies on its own to its place on the screen
 * the card opens.
 */
@Composable
private fun TeamScore(
  matchId: String,
  team1: Boolean,
  runsAndWickets: String,
  overs: String,
  modifier: Modifier = Modifier,
) {
  // Overs drop under the score when a large font leaves no room beside it.
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
    itemVerticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = runsAndWickets,
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.sharedContent(teamScoreKey(matchId, team1)),
    )
    Text(
      text = overs,
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.sharedContent(teamOversKey(matchId, team1)),
    )
  }
}

fun getSampleMatchRecord(i: Int): MatchRecord {
  return "{\"match_record_id\":\"eHBkXOi9Gxzqsd8dSP0D\$i\",\"start_date_time\":1745345640000,\"end_date_time\":1745589475307,\"team_1\":{\"team_name\":\"Raghav\",\"runs\":21,\"wickets\":7,\"balls\":22},\"team_2\":{\"team_name\":\"Archan\",\"runs\":18,\"balls\":18},\"balls_per_inning\":72,\"is_first_inning_complete\":true,\"rrr_at_second_inning_start\":\"1.83\",\"status\":\"TEAM_1_WON\",\"location\":\"Ahmedabad \",\"match_admin_id\":\"r4pkT36tARfXSv2OLx1qP8xfWzl1\",\"local_update_date_time\":1745589475307,\"server_update_date_time\":1745345691000}"
    .toKotlinObject()
}

fun getSampleRecords(): List<MatchRecord> {
  return buildList { repeat(10) { add(getSampleMatchRecord(it)) } }
}
