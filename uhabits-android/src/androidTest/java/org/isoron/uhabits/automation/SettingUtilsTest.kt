/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.isoron.uhabits.automation

import android.content.Intent
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.MediumTest
import org.isoron.uhabits.BaseAndroidTest
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@MediumTest
class SettingUtilsTest : BaseAndroidTest() {

    private fun intentWith(bundle: Bundle): Intent {
        return Intent().apply { putExtra(EXTRA_BUNDLE, bundle) }
    }

    @Test
    fun testParseIntentPrefersUuidOverId() {
        // Simulate a backup restored into a fresh install: the saved
        // action's database id now belongs to a different habit, but
        // the uuid still identifies the original one.
        val read = fixtures.createEmptyHabit()
        read.name = "Read"
        val walk = fixtures.createEmptyHabit()
        walk.name = "Walk"

        val bundle = Bundle().apply {
            putInt("action", ACTION_CHECK)
            putLong("habit", walk.id!!)
            putString("habitUuid", read.uuid)
        }

        val args = SettingUtils.parseIntent(intentWith(bundle), habitList)
        assertNotNull(args)
        assertEquals(ACTION_CHECK, args!!.action)
        assertEquals(read, args.habit)
    }

    @Test
    fun testParseIntentUnknownUuidDoesNothing() {
        val walk = fixtures.createEmptyHabit()
        walk.name = "Walk"

        val bundle = Bundle().apply {
            putInt("action", ACTION_CHECK)
            putLong("habit", walk.id!!)
            putString("habitUuid", "no-such-uuid")
        }

        assertNull(SettingUtils.parseIntent(intentWith(bundle), habitList))
    }

    @Test
    fun testParseIntentLegacyIdFallback() {
        // Actions saved by older versions have no uuid.
        val read = fixtures.createEmptyHabit()
        read.name = "Read"

        val bundle = Bundle().apply {
            putInt("action", ACTION_TOGGLE)
            putLong("habit", read.id!!)
        }

        val args = SettingUtils.parseIntent(intentWith(bundle), habitList)
        assertNotNull(args)
        assertEquals(read, args!!.habit)
    }
}
