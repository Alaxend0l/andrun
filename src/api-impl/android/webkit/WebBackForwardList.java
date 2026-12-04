/*
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * Android Translation Layer - GTK/Gles API implementation
 *
 * WebBackForwardList: the WebView's navigation history snapshot
 * returned by copyBackForwardList/saveState/restoreState. AOSP
 * declares it abstract with the concrete object built natively;
 * WebKitGTK 6.0 keeps history in the network process with no
 * per-item C API, so the fork maintains the item list Java-side
 * (WebView.internalLoadChanged appends on each committed load and
 * truncates the forward tail) behind an internal Adapter - the
 * observable contract (size/currentIndex/itemAtIndex/getCurrentItem
 * across a load sequence) matches Android.
 */
package android.webkit;

import java.util.ArrayList;
import java.util.List;

public abstract class WebBackForwardList implements Cloneable, java.io.Serializable {

    /* Concrete adapter AOSP keeps inside the WebView implementation. */
    static class Adapter extends WebBackForwardList {
        final List<WebHistoryItem> mItems = new ArrayList<WebHistoryItem>();
        int mCurrentIndex = -1;

        @Override
        public int getSize() {
            return mItems.size();
        }

        @Override
        public int getCurrentIndex() {
            return mCurrentIndex;
        }

        /* AOSP throws ArrayIndexOutOfBoundsException out of range. */
        @Override
        public WebHistoryItem getItemAtIndex(int index) {
            return mItems.get(index);
        }

        @Override
        @android.annotation.Nullable
        public WebHistoryItem getCurrentItem() {
            if (mCurrentIndex < 0 || mCurrentIndex >= mItems.size()) {
                return null;
            }
            return mItems.get(mCurrentIndex);
        }

        @Override
        protected WebBackForwardList clone() {
            Adapter copy = new Adapter();
            copy.mItems.addAll(mItems);
            copy.mCurrentIndex = mCurrentIndex;
            return copy;
        }
    }

    /* AOSP's constructor is public on the abstract base. */
    public WebBackForwardList() {
    }

    @Override
    protected abstract WebBackForwardList clone();

    public abstract int getSize();

    public abstract int getCurrentIndex();

    public abstract WebHistoryItem getItemAtIndex(int index);

    @android.annotation.Nullable
    public abstract WebHistoryItem getCurrentItem();
}
